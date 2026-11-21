package com.liaqaty.liaqaty.controller;

import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.liaqaty.liaqaty.DTO.AchievementSummary;
import com.liaqaty.liaqaty.DTO.BadgeDTO;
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

        List<BadgeDTO> placeholderBadges = List.of(
                new BadgeDTO("🏅", "40-Minute Milestone", "Complete 40 minutes of workouts", 0),
                new BadgeDTO("🔥", "3-Day Streak", "Work out 3 days in a row", 0),
                new BadgeDTO("⚡", "Consistency Starter", "Log your first workout", 0)
        );

        model.addAttribute("totalPoints", p.getTotalPoints());
        model.addAttribute("earnedBadges", p.getEarnedBadges());
        model.addAttribute("currentStreak", p.getCurrentStreak());
        model.addAttribute("totalMinutes", p.getTotalMinutes());
        model.addAttribute("remainingMinutes", p.getRemainingMinutes());
        model.addAttribute("milestoneProgress", p.getMilestoneProgress());
        model.addAttribute("badges", placeholderBadges);
        model.addAttribute("logs", progressService.getRecentWorkouts(userId, 5));
        AchievementSummary summary = progressService.calculateAchievements(
                p.getTotalMinutes(),
                p.getCurrentStreak(),
                true
        );
        model.addAttribute("badges", summary.badges());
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
