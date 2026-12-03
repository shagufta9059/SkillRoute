package com.Blogging.BloggingProject.Controller;

import com.Blogging.BloggingProject.service.DashboardService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.security.Principal;

@Controller
@Profile("!prod")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(
            DashboardService dashboardService) {

        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    public String dashboard(
            Principal principal, Model model) {

        model.addAllAttributes(
                dashboardService.getDashboard(principal.getName())
        );

        return "dashboard";
    }
}