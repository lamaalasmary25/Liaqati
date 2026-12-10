package com.liaqaty.liaqaty.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.liaqaty.liaqaty.DTO.AchievementSummary;
import com.liaqaty.liaqaty.DTO.ProgressDTO;
import com.liaqaty.liaqaty.service.AuthenticatedUserService;
import com.liaqaty.liaqaty.service.ProgressService;

@Controller
public class ProgressPageController {

    private final ProgressService progressService;
    private final AuthenticatedUserService authenticatedUserService;

    public ProgressPageController(
            ProgressService progressService,
            AuthenticatedUserService authenticatedUserService) {
        this.progressService = progressService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping("/progress")
    public String showProgress(Model model) {
        Integer userId;
        try {
            userId = authenticatedUserService.getCurrentUserId();
        } catch (IllegalStateException ex) {
            return "redirect:/login";
        }

        ProgressDTO p = progressService.getUserProgress(userId);
        AchievementSummary summary = progressService.calculateAchievements(
                p.getTotalMinutes(),
                p.getCurrentStreak(),
                true
        );

        model.addAttribute("totalPoints", p.getTotalPoints());
        model.addAttribute("earnedBadges", p.getEarnedBadges());
        model.addAttribute("currentStreak", p.getCurrentStreak());
        model.addAttribute("totalMinutes", p.getTotalMinutes());
        model.addAttribute("remainingMinutes", p.getRemainingMinutes());
        model.addAttribute("milestoneProgress", p.getMilestoneProgress());
        model.addAttribute("badges", summary.badges());
        model.addAttribute("logs", progressService.getRecentWorkouts(userId, 5));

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


