package com.liaqaty.liaqaty.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.liaqaty.liaqaty.entity.Workout;
import com.liaqaty.liaqaty.entity.WorkoutLog;
import com.liaqaty.liaqaty.service.AuthenticatedUserService;
import com.liaqaty.liaqaty.service.WorkoutService;

@RestController
@RequestMapping("/api/workouts")
public class WorkoutController {

    private final WorkoutService workoutService;
    private final AuthenticatedUserService authenticatedUserService;

    public WorkoutController(
            WorkoutService workoutService,
            AuthenticatedUserService authenticatedUserService) {
        this.workoutService = workoutService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping
    public List<Workout> getAllWorkouts() {
        return workoutService.getAllWorkouts();
    }

    @GetMapping("/history/{userId}")
    public List<WorkoutLog> getUserWorkoutHistory(@PathVariable Integer userId) {
        Integer currentUserId = authenticatedUserService.getCurrentUserId();
        if (!currentUserId.equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied to another user's history");
        }
        return workoutService.getUserWorkoutHistory(userId);
    }
}
