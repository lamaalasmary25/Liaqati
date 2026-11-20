
package com.liaqaty.liaqaty.service;
import com.liaqaty.liaqaty.DTO.AchievementSummary;
import com.liaqaty.liaqaty.DTO.BadgeDTO;
import com.liaqaty.liaqaty.DTO.ProgressDTO;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import com.liaqaty.liaqaty.entity.WorkoutLog;
import com.liaqaty.liaqaty.repository.WorkoutLogRepository;
import java.util.Collections;
import com.liaqaty.liaqaty.DTO.WorkoutLogDTO;
import com.liaqaty.liaqaty.DTO.AchievementSummary;
import com.liaqaty.liaqaty.DTO.ProgressDTO;
@Service
public class ProgressService {

    private final WorkoutLogRepository workoutLogRepository;
    //Constructor Injection, Spring makes workoutLogRepository object and add its dependencies 
    public ProgressService(WorkoutLogRepository workoutLogRepository) {
        this.workoutLogRepository = workoutLogRepository;
    }

    //Get all workout logs belonging to a user
    public List<WorkoutLog> getUserLogs(Integer userId) {
        return workoutLogRepository
                .findByUser_UserIdOrderByCompletionDateDesc(userId);
    }

    //Calculate the total workout minutes
    public int getTotalMinutes(Integer userId) {
        List<WorkoutLog> logs = getUserLogs(userId);
        int totalMinutes = 0;
        for (WorkoutLog log : logs) {
            totalMinutes += log.getDurationMinutes(); //from entity to get it from SQL
        }
        return totalMinutes;
    }

    //Calculate the minutes remaining until the next milestone
    public int getRemainingMinutes(Integer userId) {

        int totalMinutes = getTotalMinutes(userId);

        return 40 - (totalMinutes % 40); //the left over 40 minutes after getting a badge for 40 minutes
    }
    //Calculate progress toward the next 40-minute milestone
    public int getMilestoneProgress(Integer userId) {
        int totalMinutes = getTotalMinutes(userId);
        return (totalMinutes % 40) * 100 / 40;
    }
    public int calculateStreak(Set<LocalDate> workoutDays, LocalDate today) {
        if (workoutDays == null || workoutDays.isEmpty()) {
            return 0;
        }

        LocalDate latestDay = Collections.max(workoutDays);
        if (latestDay.isBefore(today.minusDays(1))) {
            return 0;
        }

        int streak = 0;
        LocalDate checkDay = latestDay;
        while (workoutDays.contains(checkDay)) {
            streak++;
            checkDay = checkDay.minusDays(1);
        }
        return streak;
    }

    public List<WorkoutLogDTO> getRecentWorkouts(Integer userId, int limit) {
        return getUserLogs(userId).stream()
                .limit(limit)
                .map(log -> new WorkoutLogDTO(
                        log.getCompletionDate() != null ? log.getCompletionDate().toLocalDate() : null,
                        log.getWorkout() != null ? log.getWorkout().getWorkoutName() : "Workout",
                        log.getDurationMinutes() != null ? log.getDurationMinutes() : 0
                ))
                .toList();
    }
    // Calculate the current consecutive workout-day streak
    public int getCurrentStreak(Integer userId) {
        List<WorkoutLog> logs = getUserLogs(userId);
        Set<LocalDate> workoutDays = new HashSet<>();
        for (WorkoutLog log : logs) {
            workoutDays.add(log.getCompletionDate().toLocalDate()); //only get dthe date
        }
        if (workoutDays.isEmpty()) {
            return 0; //no streak if there is no workout
        }

        LocalDate latestDay = workoutDays.stream()
                .max(LocalDate::compareTo) //only get recent date
                .get();

        LocalDate today = LocalDate.now();
        //A streak is still current if the latest workout was today or yesterday
        if (latestDay.isBefore(today.minusDays(1))) {
            return 0;
        }
        int streak = 0;
        LocalDate checkDay = latestDay;
        while (workoutDays.contains(checkDay)) {
            streak++;
            checkDay = checkDay.minusDays(1);
        }

        return streak;
    } public AchievementSummary calculateAchievements(int totalMinutes, int currentStreak, boolean userRegistered) {
        int joinEarned = userRegistered ? 1 : 0;
        int doingGreatEarned = currentStreak / 3;
        int goingStrongEarned = currentStreak / 10;
        int happyProgressEarned = totalMinutes >= 40 ? 1 : 0;
        int milestoneEarned = totalMinutes > 40 ? (totalMinutes - 40) / 40 : 0;

        List<BadgeDTO> badges = List.of(
                new BadgeDTO("👋", "Join Badge", "Awarded once when you register", joinEarned),
                new BadgeDTO("👏", "Your Doing Great!", "Awarded for every 3 consecutive workout days", doingGreatEarned),
                new BadgeDTO("💪", "Going Strong", "Awarded for every 10 consecutive workout days", goingStrongEarned),
                new BadgeDTO("😊", "Happy Progress", "Awarded when you reach 40 workout minutes", happyProgressEarned),
                new BadgeDTO("🏆", "Milestone", "Awarded for every additional 40 workout minutes", milestoneEarned)
        );

        int earnedBadges = joinEarned
                + doingGreatEarned
                + goingStrongEarned
                + happyProgressEarned
                + milestoneEarned;

        int totalPoints = earnedBadges * 20;

        return new AchievementSummary(badges, earnedBadges, totalPoints);
    }
    public ProgressDTO getUserProgress(Integer userId) {

        int totalMinutes = getTotalMinutes(userId);
        int remainingMinutes = getRemainingMinutes(userId);
        double milestoneProgress = getMilestoneProgress(userId);
        int currentStreak = getCurrentStreak(userId);

        AchievementSummary summary = calculateAchievements(totalMinutes, currentStreak, true);

        return new ProgressDTO(
                totalMinutes,
                remainingMinutes,
                milestoneProgress,
                currentStreak,
                summary.totalPoints(),
                summary.earnedBadges()
        );
    }}
