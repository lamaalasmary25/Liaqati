package com.liaqaty.liaqaty.controller;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.liaqaty.liaqaty.service.AuthenticatedUserService;
import com.liaqaty.liaqaty.service.WorkoutService;

@Controller
@RequestMapping("/diary")
public class DiaryPageController {

    private final WorkoutService workoutService;
    private final AuthenticatedUserService authenticatedUserService;

    public DiaryPageController(
            WorkoutService workoutService,
            AuthenticatedUserService authenticatedUserService) {
        this.workoutService = workoutService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping
    public String showDiary(Model model) {
        model.addAttribute("workouts", workoutService.getAllWorkouts());
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("currentTime", LocalTime.now().truncatedTo(ChronoUnit.MINUTES));

        try {
            Integer userId = authenticatedUserService.getCurrentUserId();
            model.addAttribute("history", workoutService.getUserWorkoutHistory(userId));
        } catch (IllegalStateException ex) {
            return "redirect:/login";
        }

        return "diary";
    }
}
