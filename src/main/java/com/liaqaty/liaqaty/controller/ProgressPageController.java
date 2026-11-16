
package com.liaqaty.liaqaty.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import com.liaqaty.liaqaty.DTO.ProgressDTO;
import com.liaqaty.liaqaty.service.ProgressService;

@Controller
public class ProgressPageController {

    private final ProgressService progressService;

    public ProgressPageController(ProgressService progressService) {
        this.progressService = progressService;
    }

    @GetMapping("/progress/{userId}")
    public String showProgress(@PathVariable Integer userId, Model model) {
        ProgressDTO p = progressService.getUserProgress(userId);

        model.addAttribute("totalPoints", p.getTotalPoints());
        model.addAttribute("earnedBadges", p.getEarnedBadges());
        model.addAttribute("currentStreak", p.getCurrentStreak());
        model.addAttribute("totalMinutes", p.getTotalMinutes());
        model.addAttribute("remainingMinutes", p.getRemainingMinutes());
        model.addAttribute("milestoneProgress", p.getMilestoneProgress());

        return "progress";
    }

    @GetMapping("/calorie-calculator")
    public String showCalorieCalculator() {
        return "calorie-calculator";
    }

    @GetMapping("/water-reminder")
    public String showWaterReminder() {
        return "water-reminder";
    }

    @GetMapping("/rest-timer")
    public String showRestTimer() {
        return "rest-timer";
    }
}
