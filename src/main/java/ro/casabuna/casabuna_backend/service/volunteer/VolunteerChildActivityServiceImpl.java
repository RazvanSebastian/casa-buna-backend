package ro.casabuna.casabuna_backend.service.volunteer;

import lombok.AllArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.casabuna.casabuna_backend.exception.ResourceNotFound;
import ro.casabuna.casabuna_backend.model.dto.activity.AccumulationPeriod;
import ro.casabuna.casabuna_backend.model.dto.activity.ChildActivityResponseDto;
import ro.casabuna.casabuna_backend.model.dto.activity.ChildActivityStatus;
import ro.casabuna.casabuna_backend.model.dto.activity.CreateChildActivityDto;
import ro.casabuna.casabuna_backend.model.dto.activity.TransactionType;
import ro.casabuna.casabuna_backend.model.entity.UserEntity;
import ro.casabuna.casabuna_backend.model.entity.activity.ActivityTypeEntity;
import ro.casabuna.casabuna_backend.model.entity.activity.ChildActivityEntity;
import ro.casabuna.casabuna_backend.model.entity.activity.PointsSummaryEntity;
import ro.casabuna.casabuna_backend.model.entity.activity.PointsTransactionEntity;
import ro.casabuna.casabuna_backend.model.mapper.activity.ChildActivityMapper;
import ro.casabuna.casabuna_backend.repository.*;

import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;

@AllArgsConstructor
@Service
public class VolunteerChildActivityServiceImpl implements VolunteerChildActivityService {

    private final ChildActivityRepository childActivityRepository;
    private final ActivityTypeRepository activityTypeRepository;

    private final UserRepository userRepository;
    private final TeamRepository teamRepository;

    private final PointsSummaryRepository pointsSummaryRepository;
    private final PointsTransactionRepository pointsTransactionRepository;

    private final VolunteerChildAssignmentRepository volunteerChildAssignmentRepository;

    private final ChildActivityMapper childActivityMapper;

    @Override
    @Transactional
    public ChildActivityResponseDto create(CreateChildActivityDto dto, Long volunteerId) {
        var isChildAssignedToVolunteer = volunteerChildAssignmentRepository.existsByVolunteerIdAndChildIdAndTeamId(volunteerId, dto.childId(), dto.teamId());
        if (!isChildAssignedToVolunteer) {
            throw new AccessDeniedException("You do not have rights to add activity to unassigned child");
        }

        // Load entities
        var child = userRepository.getReferenceById(dto.childId());
        var volunteer = userRepository.getReferenceById(volunteerId);
        var activityType = activityTypeRepository.findById(dto.activityTypeId())
                .orElseThrow(() -> new ResourceNotFound("Activity type with id " + dto.activityTypeId() + " not found"));
        var team = teamRepository.getReferenceById(dto.teamId());

        // Check accumulation rules
        var pointsAwarded = calculatePointsAwarded(dto.childId(), activityType, dto.completedAt());

        // Create child activity
        var childActivity = ChildActivityEntity.builder()
                .completedAt(dto.completedAt())
                .notes(dto.notes())
                .activityType(activityType)
                .child(child)
                .volunteer(volunteer)
                .team(team)
                .status(ChildActivityStatus.ACTIVE)
                .build();
        childActivity = childActivityRepository.save(childActivity);

        // Create points transaction
        PointsTransactionEntity transaction = PointsTransactionEntity.builder()
                .childActivity(childActivity)
                .childId(dto.childId())
                .volunteerId(volunteerId)
                .activityTypeId(activityType.getId())
                .teamId(dto.teamId())
                .pointsAwarded(pointsAwarded)
                .transactionType(TransactionType.EARNED)
                .effectiveAt(dto.completedAt())
                .createdAt(LocalDateTime.now())
                .build();
        pointsTransactionRepository.save(transaction);

        // Update points summary
        updatePointsSummary(dto.childId(), pointsAwarded);

        return childActivityMapper.toDto(childActivity);
    }

    @Override
    @Transactional
    public void cancel(Long id, Long volunteerId) {
        var childActivity = childActivityRepository.findByIdAndVolunteerId(id, volunteerId)
                .orElseThrow(() -> new ResourceNotFound("Child activity not found"));

        var reducedPoints = -childActivity.getActivityType().getPointsPerCompletion();

        // Create correction transaction to reverse points
        var correction = PointsTransactionEntity.builder()
                .childActivity(childActivity)
                .childId(childActivity.getChild().getId())
                .volunteerId(childActivity.getVolunteer() != null ? childActivity.getVolunteer().getId() : volunteerId)
                .activityTypeId(childActivity.getActivityType().getId())
                .teamId(childActivity.getTeam() != null ? childActivity.getTeam().getId() : null)
                .pointsAwarded(reducedPoints)
                .transactionType(TransactionType.CORRECTION)
                .effectiveAt(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();
        pointsTransactionRepository.save(correction);

        // Update points summary
        updatePointsSummary(childActivity.getChild().getId(), reducedPoints);

        // Set status to cancelled instead of deleting
        childActivity.setStatus(ChildActivityStatus.CANCELLED);
        childActivity.setCancelledAt(LocalDateTime.now());
        childActivity.setCancelledByUserId(volunteerId);
        childActivityRepository.save(childActivity);
    }

    private LocalDateTime getPeriodStartDate(AccumulationPeriod period, LocalDateTime completedAt) {
        return switch (period) {
            case WEEK ->
                    completedAt.with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY)).toLocalDate().atStartOfDay();
            case MONTH -> completedAt.with(TemporalAdjusters.firstDayOfMonth()).toLocalDate().atStartOfDay();
            case YEAR -> completedAt.with(TemporalAdjusters.firstDayOfYear()).toLocalDate().atStartOfDay();
            default -> completedAt;
        };
    }

    private int calculatePointsAwarded(Long childId, ActivityTypeEntity activityType, LocalDateTime completedAt) {
        if (activityType.getAccumulationPeriod() == AccumulationPeriod.NONE) {
            return activityType.getPointsPerCompletion();
        }

        LocalDateTime startDate = getPeriodStartDate(activityType.getAccumulationPeriod(), completedAt);
        long count = childActivityRepository.countByChildIdAndActivityTypeIdAndCompletedAtAfter(
                childId,
                activityType.getId(),
                startDate
        );

        if (activityType.getMaxAccumulatedActivities() != null && count >= activityType.getMaxAccumulatedActivities()) {
            return 0; // Limit exceeded, no points awarded
        }

        return activityType.getPointsPerCompletion();
    }

    private void updatePointsSummary(Long childId, int pointsDelta) {
        PointsSummaryEntity summary = pointsSummaryRepository.findByChildId(childId)
                .orElseGet(() -> {
                    UserEntity child = userRepository.getReferenceById(childId);
                    PointsSummaryEntity newSummary = PointsSummaryEntity.builder()
                            .child(child)
                            .totalPoints(0)
                            .lastCalculatedAt(LocalDateTime.now())
                            .build();
                    return pointsSummaryRepository.save(newSummary);
                });

        summary.setTotalPoints(summary.getTotalPoints() + pointsDelta);
        summary.setLastCalculatedAt(LocalDateTime.now());
    }
}
