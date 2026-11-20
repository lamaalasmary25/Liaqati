package com.liaqaty.liaqaty.DTO;

import java.time.LocalDate;

public record BadgeDTO(
        String icon,
        String name,
        String description,
        int timesEarned) {
}
