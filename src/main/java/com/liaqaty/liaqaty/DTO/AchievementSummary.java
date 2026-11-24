package com.liaqaty.liaqaty.DTO;

import java.util.List;

public record AchievementSummary(
        List<BadgeDTO> badges,
        int earnedBadges,
        int totalPoints) {
}
