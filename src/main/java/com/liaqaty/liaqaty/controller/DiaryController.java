

package com.liaqaty.liaqaty.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.liaqaty.liaqaty.entity.WorkoutLog;
import com.liaqaty.liaqaty.service.AuthenticatedUserService;
import com.liaqaty.liaqaty.service.WorkoutService;

@RestController
@RequestMapping("/api/diary")
public class DiaryController {

    private final WorkoutService workoutService;
    private final AuthenticatedUserService authenticatedUserService;

    public DiaryController(
            WorkoutService workoutService,
            AuthenticatedUserService authenticatedUserService) {
        this.workoutService = workoutService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @PostMapping
    public WorkoutLog saveWorkoutLog(
            @RequestParam Integer workoutId,
            @RequestParam Integer durationMinutes,
            @RequestParam LocalDate date,
            @RequestParam LocalTime time) {

        Integer userId = authenticatedUserService.getCurrentUserId();

        LocalDateTime completionDate = LocalDateTime.of(date, time);

        return workoutService.saveWorkoutLog(
                userId,
                workoutId,
                durationMinutes,
                completionDate
        );
    }
}
