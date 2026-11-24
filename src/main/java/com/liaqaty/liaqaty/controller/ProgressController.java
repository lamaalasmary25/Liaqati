
package com.liaqaty.liaqaty.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.liaqaty.liaqaty.entity.WorkoutLog;
import com.liaqaty.liaqaty.service.ProgressService;

@Controller
@RequestMapping("/progress")
public class ProgressController {

    private final ProgressService ProgressService;

    public ProgressController(ProgressService ProgressService) {
        this.ProgressService = ProgressService;
    }

    @GetMapping("/{userId}")
    public String showProgress(@PathVariable Integer userId, Model model) {

        List<WorkoutLog> logs = ProgressService.getUserLogs(userId);

        model.addAttribute("logs", logs);
        model.addAttribute("totalMinutes",
                ProgressService.getTotalMinutes(userId));

        model.addAttribute("remainingMinutes",
                ProgressService.getRemainingMinutes(userId));

        model.addAttribute("milestoneProgress",
                ProgressService.getMilestoneProgress(userId));

        model.addAttribute("currentStreak",
                ProgressService.getCurrentStreak(userId));

        // Temporary values until badge implementation is integrated
        model.addAttribute("totalPoints", 0);
        model.addAttribute("earnedBadges", 0);
        model.addAttribute("badges", List.of());

        return "progress";
    }
}
