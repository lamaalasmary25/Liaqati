package com.liaqaty.liaqaty.DTO;

import java.time.LocalDate;

public record WorkoutLogDTO(
        LocalDate date,
        String workoutName,
        int minutes) {
}
