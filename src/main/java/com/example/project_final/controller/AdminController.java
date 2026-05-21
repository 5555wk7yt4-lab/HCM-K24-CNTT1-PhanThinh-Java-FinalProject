package com.example.project_final.controller;

import com.example.project_final.dto.DashboardStatsResponse;
import com.example.project_final.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final DashboardService dashboardService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        DashboardStatsResponse stats = dashboardService.getDashboardStats();
        model.addAttribute("stats", stats);
        model.addAttribute("title", "Admin Dashboard");
        return "admin/dashboard";
    }
}

