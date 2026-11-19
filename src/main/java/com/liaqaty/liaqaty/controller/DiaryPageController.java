package com.liaqaty.liaqaty.controller;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.RequestMapping;
import com.liaqaty.liaqaty.service.WorkoutService;
@Controller
//this code is just for displaying the base Diary page with all the starting data, thats why we used controller
// because we pass logic to model and then to view which is our HTML page 
@RequestMapping("/diary")   //base URL of tyhis page 
public class DiaryPageController {

    private final WorkoutService workoutService;

    public DiaryPageController(WorkoutService workoutService) {
        this.workoutService = workoutService;
    }
    @GetMapping   //which HTML method would activate this method
    // so GET/diary
    public String showDiary(Model model) {
        model.addAttribute("workouts", workoutService.getAllWorkouts());
        model.addAttribute("today", LocalDate.now());
        model.addAttribute("currentTime", LocalTime.now());

        return "diary";
    }
}
