package ro.casabuna.casabuna_backend.service.volunteer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.transaction.TestTransaction;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ro.casabuna.casabuna_backend.configuration.security.jwt.UserPrincipal;
import ro.casabuna.casabuna_backend.exception.ResourceNotFound;
import ro.casabuna.casabuna_backend.model.dto.activity.AccumulationPeriod;
import ro.casabuna.casabuna_backend.model.dto.activity.ChildActivityStatus;
import ro.casabuna.casabuna_backend.model.dto.activity.CreateChildActivityDto;
import ro.casabuna.casabuna_backend.model.dto.activity.TransactionType;
import ro.casabuna.casabuna_backend.model.entity.UserEntity;
import ro.casabuna.casabuna_backend.model.entity.activity.ActivityTypeEntity;
import ro.casabuna.casabuna_backend.model.entity.activity.PointsTransactionEntity;
import ro.casabuna.casabuna_backend.model.entity.team.TeamEntity;
import ro.casabuna.casabuna_backend.model.entity.team.VolunteerChildAssignmentEntity;
import ro.casabuna.casabuna_backend.repository.*;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ActiveProfiles("test")
@Transactional(propagation = Propagation.REQUIRES_NEW)
@SpringBootTest
@Testcontainers
public class VolunteerChildActivityServiceIntegrationTest {

    private UserEntity volunteer;
    private UserEntity child;
    private ActivityTypeEntity activityType;

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgresqlContainer = new PostgreSQLContainer<>("postgres:18.6");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private ActivityTypeRepository activityTypeRepository;

    @Autowired
    private VolunteerChildAssignmentRepository volunteerChildAssignmentRepository;

    @Autowired
    private ChildActivityRepository childActivityRepository;

    @Autowired
    private PointsTransactionRepository pointsTransactionRepository;

    @Autowired
    private PointsSummaryRepository pointsSummaryRepository;

    @Autowired
    private VolunteerChildActivityService volunteerChildActivityService;

    @BeforeEach
    public void setUp() {
        var team = teamRepository.save(TeamEntity.builder().name("Test Team").build());
        volunteer = userRepository.save(UserEntity.builder().email("volunteer@test.ro").build());
        child = userRepository.save(UserEntity.builder().email("child@test.ro").build());
        activityType = activityTypeRepository.save(
                ActivityTypeEntity.builder()
                        .name("Test Activity")
                        .pointsPerCompletion(10)
                        .accumulationPeriod(AccumulationPeriod.NONE)
                        .isActive(true)
                        .build()
        );
        volunteerChildAssignmentRepository.save(
                VolunteerChildAssignmentEntity.builder()
                        .volunteer(volunteer)
                        .child(child)
                        .team(team)
                        .build()
        );
        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(
                        new UserPrincipal(volunteer.getId(), "volunteer@test.ro"),
                        null,
                        Collections.emptyList()
                )
        );
    }

    @Test
    public void shouldCreateActivity() {
        // given
        var dto = new CreateChildActivityDto(
                child.getId(),
                activityType.getId(),
                LocalDateTime.now(),
                "Test notes"
        );

        // when
        var result = volunteerChildActivityService.create(dto, volunteer.getId());

        // then
        assertNotNull(result.activity().id());
        assertEquals(child.getId(), result.activity().childId());
        assertEquals(activityType.getId(), result.activity().activityTypeId());
        assertEquals("Test notes", result.activity().notes());
        assertEquals(10, result.totalAccumulatedPoints());

        var transaction = pointsTransactionRepository.findAll().get(0);
        assertNotNull(transaction);
        assertEquals(10, transaction.getPointsAwarded());

        var summary = pointsSummaryRepository.findByChildId(child.getId()).orElseThrow();
        assertEquals(10, summary.getTotalPoints());
    }

    @Test
    public void shouldCancelActivity() {
        // given
        var dto = new CreateChildActivityDto(
                child.getId(),
                activityType.getId(),
                LocalDateTime.now(),
                "Test notes"
        );
        var createdActivity = volunteerChildActivityService.create(dto, volunteer.getId());

        // when
        volunteerChildActivityService.cancel(createdActivity.activity().id(), volunteer.getId());

        // then
        var cancelledActivity = childActivityRepository.findById(createdActivity.activity().id()).orElseThrow();
        assertEquals(ChildActivityStatus.CANCELLED, cancelledActivity.getStatus());
        assertNotNull(cancelledActivity.getCancelledAt());
        assertEquals(volunteer.getId(), cancelledActivity.getCancelledByUserId());

        var transactions = pointsTransactionRepository.findAll();
        assertEquals(2, transactions.size());
        assertEquals(-10, transactions.get(1).getPointsAwarded());

        var summary = pointsSummaryRepository.findByChildId(child.getId()).orElseThrow();
        assertEquals(0, summary.getTotalPoints());
    }

    @Test
    public void shouldOnlyDeductPointsWhenCancellationDropsWeeklyActivitiesBelowMaximum() {
        // given
        activityType.setPointsPerCompletion(1);
        activityType.setAccumulationPeriod(AccumulationPeriod.WEEK);
        activityType.setMaxAccumulatedActivities(2);
        activityTypeRepository.save(activityType);
        var monday = LocalDateTime.of(2026, 1, 5, 9, 0);

        var first = volunteerChildActivityService.create(
                new CreateChildActivityDto(child.getId(), activityType.getId(), monday, "First lesson"),
                volunteer.getId()
        );
        var second = volunteerChildActivityService.create(
                new CreateChildActivityDto(child.getId(), activityType.getId(), monday.plusHours(1), "Second lesson"),
                volunteer.getId()
        );
        var third = volunteerChildActivityService.create(
                new CreateChildActivityDto(child.getId(), activityType.getId(), monday.plusHours(2), "Third lesson"),
                volunteer.getId()
        );

        assertEquals(2, third.totalAccumulatedPoints());

        // when the active count remains at the weekly maximum
        var firstCancellation = volunteerChildActivityService.cancel(first.activity().id(), volunteer.getId());

        // then the cancellation records no point deduction
        assertEquals(2, firstCancellation.totalAccumulatedPoints());

        // when the active count drops below the weekly maximum
        var secondCancellation = volunteerChildActivityService.cancel(second.activity().id(), volunteer.getId());

        // then one point is deducted without changing prior transactions
        assertEquals(1, secondCancellation.totalAccumulatedPoints());
        var corrections = pointsTransactionRepository.findAll().stream()
                .filter(transaction -> transaction.getTransactionType() == TransactionType.CORRECTION)
                .map(PointsTransactionEntity::getPointsAwarded)
                .toList();
        assertEquals(2, corrections.size());
        assertTrue(corrections.contains(0));
        assertTrue(corrections.contains(-1));
    }
}
