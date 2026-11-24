package com.liaqaty.liaqaty.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.liaqaty.liaqaty.DTO.ProgressDTO;
import com.liaqaty.liaqaty.service.AuthenticatedUserService;
import com.liaqaty.liaqaty.service.ProgressService;

@RestController
@RequestMapping("/api/progress")
public class ProgressController {

    private final ProgressService progressService;
    private final AuthenticatedUserService authenticatedUserService;

    public ProgressController(
            ProgressService progressService,
            AuthenticatedUserService authenticatedUserService) {
        this.progressService = progressService;
        this.authenticatedUserService = authenticatedUserService;
    }

    @GetMapping
    public ProgressDTO getUserProgress() {
        Integer userId = authenticatedUserService.getCurrentUserId();
        return progressService.getUserProgress(userId);
    }
}
