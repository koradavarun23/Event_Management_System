package com.eventmgmt.controller;

import com.eventmgmt.dto.DashboardResponse;
import com.eventmgmt.service.EventManagementService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller handling GET /api/dashboard.
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final EventManagementService service;

    public DashboardController(EventManagementService service) {
        this.service = service;
    }

    @GetMapping({"", "/"})
    public DashboardResponse getDashboardStats() {
        return service.getDashboardStats();
    }
}
