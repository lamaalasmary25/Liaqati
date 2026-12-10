
package com.liaqaty.liaqaty.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.liaqaty.liaqaty.entity.User;
import com.liaqaty.liaqaty.entity.Workout;
import com.liaqaty.liaqaty.entity.WorkoutLog;
import com.liaqaty.liaqaty.repository.UserRepository;
import com.liaqaty.liaqaty.repository.WorkoutLogRepository;
import com.liaqaty.liaqaty.repository.WorkoutRepository;

@Service
public class WorkoutService {

    private final WorkoutRepository workoutRepository;
    private final WorkoutLogRepository workoutLogRepository;
    private final UserRepository userRepository;

    public WorkoutService(
            WorkoutRepository workoutRepository,
            WorkoutLogRepository workoutLogRepository,
            UserRepository userRepository) {

        this.workoutRepository = workoutRepository;
        this.workoutLogRepository = workoutLogRepository;
        this.userRepository = userRepository;
    }

    public WorkoutLog saveWorkoutLog(
            Integer userId,
            Integer workoutId,
            Integer durationMinutes,
            LocalDateTime completionDate) {

        if (durationMinutes == null || durationMinutes <= 0) {
            throw new IllegalArgumentException(
                    "Duration must be greater than 0");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalStateException("User not found: " + userId));

        Workout workout = workoutRepository.findById(workoutId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Workout not found: " + workoutId));

        WorkoutLog log = new WorkoutLog();
        log.setUser(user);
        log.setWorkout(workout);
        log.setCompletionDate(completionDate);
        log.setDurationMinutes(durationMinutes);

        return workoutLogRepository.save(log);
    }

    public List<Workout> getAllWorkouts() {
        return workoutRepository.findAll();
    }

    public Workout getWorkoutById(Integer workoutId) {
        return workoutRepository.findById(workoutId)
                .orElseThrow(() ->
                        new RuntimeException("Workout not found"));
    }

    public List<WorkoutLog> getUserWorkoutHistory(Integer userId) {
        return workoutLogRepository
                .findByUser_UserIdOrderByCompletionDateDesc(userId);
    }
}
