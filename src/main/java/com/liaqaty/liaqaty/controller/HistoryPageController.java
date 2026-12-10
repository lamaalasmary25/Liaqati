
package com.liaqaty.liaqaty.controller;

import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.liaqaty.liaqaty.entity.WorkoutLog;
import com.liaqaty.liaqaty.service.AuthenticatedUserService;
import com.liaqaty.liaqaty.service.WorkoutService;

@Controller
public class HistoryPageController {

    private final WorkoutService workoutService;
    private final AuthenticatedUserService authenticatedUserService;

    public HistoryPageController(
            WorkoutService workoutService,
            AuthenticatedUserService authenticatedUserService) {

        this.workoutService = workoutService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping("/history")
    public String showHistory(Model model) {

        List<WorkoutLog> workoutLogs = Collections.emptyList();

        try {
            Integer userId = authenticatedUserService.getCurrentUserId();
            workoutLogs = workoutService.getUserWorkoutHistory(userId);

        } catch (IllegalStateException ignored) {
            return "redirect:/login";
        }

        model.addAttribute("logs", workoutLogs);
        model.addAttribute("total", workoutLogs.size());

        return "history";
    }
}

