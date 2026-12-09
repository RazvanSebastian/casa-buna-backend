package ro.casabuna.casabuna_backend.service.volunteer;

import lombok.AllArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.casabuna.casabuna_backend.exception.ResourceConditionUnsatisfiedException;
import ro.casabuna.casabuna_backend.exception.ResourceNotFound;
import ro.casabuna.casabuna_backend.model.dto.activity.AccumulationPeriod;
import ro.casabuna.casabuna_backend.model.dto.activity.ChildActivityCreateResponseDto;
import ro.casabuna.casabuna_backend.model.dto.activity.ChildActivityCancelResponseDto;
import ro.casabuna.casabuna_backend.model.dto.activity.ChildActivityHistoryResponseDto;
import ro.casabuna.casabuna_backend.model.dto.activity.ChildActivityStatus;
import ro.casabuna.casabuna_backend.model.dto.activity.CreateChildActivityDto;
import ro.casabuna.casabuna_backend.model.dto.activity.TransactionType;
import ro.casabuna.casabuna_backend.model.dto.team.member.TeamChildDto;
import ro.casabuna.casabuna_backend.model.entity.UserEntity;
import ro.casabuna.casabuna_backend.model.entity.activity.ActivityTypeEntity;
import ro.casabuna.casabuna_backend.model.entity.activity.ChildActivityEntity;
import ro.casabuna.casabuna_backend.model.entity.activity.PointsSummaryEntity;
import ro.casabuna.casabuna_backend.model.entity.activity.PointsTransactionEntity;
import ro.casabuna.casabuna_backend.model.mapper.activity.ChildActivityMapper;
import ro.casabuna.casabuna_backend.model.mapper.user.UserMapper;
import ro.casabuna.casabuna_backend.repository.*;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

@AllArgsConstructor
@Service
public class VolunteerChildActivityServiceImpl implements VolunteerChildActivityService {

    private final ChildActivityRepository childActivityRepository;
    private final ActivityTypeRepository activityTypeRepository;

    private final UserRepository userRepository;
    private final PointsSummaryRepository pointsSummaryRepository;
    private final PointsTransactionRepository pointsTransactionRepository;

    private final VolunteerChildAssignmentRepository volunteerChildAssignmentRepository;

    private final ChildActivityMapper childActivityMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public ChildActivityCreateResponseDto create(CreateChildActivityDto dto, Long volunteerId) {
        var assignments = volunteerChildAssignmentRepository.findAllByVolunteerIdAndChildIdForUpdate(volunteerId, dto.childId());
        if (assignments.isEmpty()) {
            throw new AccessDeniedException("You do not have rights to add activity to unassigned child");
        }

        // Load entities
        var child = userRepository.findByIdForUpdates(dto.childId())
                .orElseThrow(() -> new ResourceNotFound("Child not found"));
        var volunteer = userRepository.getReferenceById(volunteerId);
        var activityType = activityTypeRepository.findByIdForUpdate(dto.activityTypeId())
                .filter(ActivityTypeEntity::getIsActive)
                .orElseThrow(() -> new ResourceNotFound("Activity type with id " + dto.activityTypeId() + " not found"));

        // Check accumulation rules
        var pointsAwarded = calculatePointsAwarded(dto.childId(), activityType, dto.completedAt());

        // Create child activity
        var childActivity = ChildActivityEntity.builder()
                .completedAt(dto.completedAt())
                .notes(dto.notes())
                .activityType(activityType)
                .child(child)
                .volunteer(volunteer)
                .status(ChildActivityStatus.ACTIVE)
                .build();
        childActivity = childActivityRepository.save(childActivity);

        // Create points transaction
        PointsTransactionEntity transaction = PointsTransactionEntity.builder()
                .childActivity(childActivity)
                .childId(dto.childId())
                .volunteerId(volunteerId)
                .activityTypeId(activityType.getId())
                .pointsAwarded(pointsAwarded)
                .transactionType(TransactionType.EARNED)
                .effectiveAt(dto.completedAt())
                .build();
        pointsTransactionRepository.save(transaction);

        // Update points summary
        var pointsSummary = updatePointsSummary(dto.childId(), pointsAwarded);

        return new ChildActivityCreateResponseDto(
                childActivityMapper.toDto(childActivity),
                pointsSummary.getTotalPoints()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public ChildActivityHistoryResponseDto findHistory(Long childId, YearMonth month, Long volunteerId) {
        var isChildAssignedToVolunteer = volunteerChildAssignmentRepository.existsByVolunteerIdAndChildId(volunteerId, childId);
        if (!isChildAssignedToVolunteer) {
            throw new AccessDeniedException("You do not have rights to view activity history for this child");
        }

        var monthStart = month.atDay(1).atStartOfDay();
        var nextMonthStart = month.plusMonths(1).atDay(1).atStartOfDay();
        var activeActivities = childActivityRepository
                .findAllByChildIdAndVolunteerIdAndCompletedAtBetween(childId, volunteerId, monthStart, nextMonthStart)
                .stream()
                .filter(activity -> activity.getStatus() == ChildActivityStatus.ACTIVE)
                .toList();
        var totalAccumulatedPoints = pointsSummaryRepository.findByChildId(childId)
                .map(PointsSummaryEntity::getTotalPoints)
                .orElse(0);
        return new ChildActivityHistoryResponseDto(
                activeActivities.stream().map(childActivityMapper::toDto).toList(),
                totalAccumulatedPoints
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamChildDto> findAssignedChildren(Long volunteerId) {
        return volunteerChildAssignmentRepository.findDistinctChildrenByVolunteerId(volunteerId)
                .stream()
                .map(userMapper::toTeamChildDto)
                .toList();
    }

    @Override
    @Transactional
    public ChildActivityCancelResponseDto cancel(Long id, Long volunteerId) {
        var childActivity = childActivityRepository.findActiveByIdAndVolunteerId(id, volunteerId)
                .orElseThrow(() -> new ResourceNotFound("Child activity not found"));

        userRepository.findByIdForUpdates(childActivity.getChild().getId())
                .orElseThrow(() -> new ResourceNotFound("Child not found"));

        childActivity = childActivityRepository.findActiveByIdAndVolunteerId(id, volunteerId)
                .orElseThrow(() -> new ResourceNotFound("Child activity not found"));

        var reducedPoints = calculateCancellationPoints(childActivity);

        // Preserve history by recording only the capped-period total change caused by this cancellation.
        pointsTransactionRepository.save(createCorrectionTransaction(childActivity, reducedPoints));

        // Update points summary
        var pointsSummary = updatePointsSummary(childActivity.getChild().getId(), reducedPoints);

        // Set status to cancelled instead of deleting
        childActivity.setStatus(ChildActivityStatus.CANCELLED);
        childActivity.setCancelledAt(LocalDateTime.now());
        childActivity.setCancelledByUserId(volunteerId);
        childActivityRepository.save(childActivity);

        return new ChildActivityCancelResponseDto(pointsSummary.getTotalPoints());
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

    private LocalDateTime getPeriodEndDate(AccumulationPeriod period, LocalDateTime periodStart) {
        return switch (period) {
            case WEEK -> periodStart.plusWeeks(1);
            case MONTH -> periodStart.plusMonths(1);
            case YEAR -> periodStart.plusYears(1);
            case NONE -> periodStart;
        };
    }

    private int calculateCancellationPoints(ChildActivityEntity childActivity) {
        var activityType = childActivity.getActivityType();
        var accumulationPeriod = activityType.getAccumulationPeriod();
        var maxAccumulatedActivities = activityType.getMaxAccumulatedActivities();
        if (accumulationPeriod == AccumulationPeriod.NONE || maxAccumulatedActivities == null) {
            return -activityType.getPointsPerCompletion();
        }

        var periodStart = getPeriodStartDate(accumulationPeriod, childActivity.getCompletedAt());
        var periodEnd = getPeriodEndDate(accumulationPeriod, periodStart);
        var activeCountBeforeCancellation = childActivityRepository.countActiveByChildIdAndActivityTypeIdAndCompletedAtBetween(
                childActivity.getChild().getId(), activityType.getId(), periodStart, periodEnd);
        var activeCountAfterCancellation = activeCountBeforeCancellation - 1;
        var pointsBeforeCancellation = Math.min(activeCountBeforeCancellation, maxAccumulatedActivities)
                * activityType.getPointsPerCompletion();
        var pointsAfterCancellation = Math.min(activeCountAfterCancellation, maxAccumulatedActivities)
                * activityType.getPointsPerCompletion();
        return Math.toIntExact(pointsAfterCancellation - pointsBeforeCancellation);
    }

    private PointsTransactionEntity createCorrectionTransaction(ChildActivityEntity childActivity, int pointsAwarded) {
        return PointsTransactionEntity.builder()
                .childActivity(childActivity)
                .childId(childActivity.getChild().getId())
                .volunteerId(childActivity.getVolunteer() != null ? childActivity.getVolunteer().getId() : null)
                .activityTypeId(childActivity.getActivityType().getId())
                .pointsAwarded(pointsAwarded)
                .transactionType(TransactionType.CORRECTION)
                .effectiveAt(LocalDateTime.now())
                .build();
    }

    private int calculatePointsAwarded(Long childId, ActivityTypeEntity activityType, LocalDateTime completedAt) {
        if (activityType.getAccumulationPeriod() == AccumulationPeriod.NONE) {
            return activityType.getPointsPerCompletion();
        }

        LocalDateTime startDate = getPeriodStartDate(activityType.getAccumulationPeriod(), completedAt);
        LocalDateTime endDate = getPeriodEndDate(activityType.getAccumulationPeriod(), startDate);
        long count = childActivityRepository.countActiveByChildIdAndActivityTypeIdAndCompletedAtBetween(
                childId,
                activityType.getId(),
                startDate,
                endDate
        );

        if (activityType.getMaxAccumulatedActivities() != null && count >= activityType.getMaxAccumulatedActivities()) {
            return 0; // Limit exceeded, no points awarded
        }

        return activityType.getPointsPerCompletion();
    }

    private PointsSummaryEntity updatePointsSummary(Long childId, int pointsDelta) {
        PointsSummaryEntity summary = pointsSummaryRepository.findByChildId(childId)
                .orElseGet(() -> {
                    if (pointsDelta < 0) {
                        throw new ResourceConditionUnsatisfiedException("Points summary not found for child");
                    }
                    UserEntity child = userRepository.getReferenceById(childId);
                    PointsSummaryEntity newSummary = PointsSummaryEntity.builder()
                            .child(child)
                            .totalPoints(0)
                            .lastCalculatedAt(LocalDateTime.now())
                            .build();
                    return pointsSummaryRepository.save(newSummary);
                });

        int updatedTotalPoints = summary.getTotalPoints() + pointsDelta;
        if (updatedTotalPoints < 0) {
            throw new ResourceConditionUnsatisfiedException("Points summary would become negative");
        }

        summary.setTotalPoints(updatedTotalPoints);
        summary.setLastCalculatedAt(LocalDateTime.now());
        return summary;
    }
}
