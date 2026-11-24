package com.liaqaty.liaqaty.service;

import com.liaqaty.liaqaty.entity.Workout;
import com.liaqaty.liaqaty.entity.WorkoutLog;
import com.liaqaty.liaqaty.repository.WorkoutRepository;
import com.liaqaty.liaqaty.repository.UserRepository;
import com.liaqaty.liaqaty.repository.WorkoutLogRepository;
import com.liaqaty.liaqaty.entity.User;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import java.util.List;
/*Service tells Spring that it should manage this  Service, MEANING when we call it in Workout controller, Spring would make
an object of it on its own, and inject the dependencies */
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
            throw new IllegalArgumentException("Duration must be greater than 0 minutes");
        }

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException("User not found: " + userId));

        Workout workout = workoutRepository.findById(workoutId)
                .orElseThrow(() -> new IllegalArgumentException("Workout not found: " + workoutId));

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
                .orElseThrow(() -> new RuntimeException("Workout not found"));
    }
    public List<WorkoutLog> getUserWorkoutHistory(Integer userId) {
        return workoutLogRepository.findByUser_UserIdOrderByCompletionDateDesc(userId);
    }
	
}
