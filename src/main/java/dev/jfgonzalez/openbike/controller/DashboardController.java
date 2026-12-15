package dev.jfgonzalez.openbike.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import dev.jfgonzalez.openbike.service.DashboardService;

@Controller
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    public String index(Model model) {
        model.addAttribute("totalCompeticiones", dashboardService.totalCompeticiones());
        model.addAttribute("totalEtapas", dashboardService.totalEtapas());
        model.addAttribute("totalCorredores", dashboardService.totalCorredores());
        model.addAttribute("totalEquipos", dashboardService.totalEquipos());
        model.addAttribute("ultimasEtapas", dashboardService.ultimasEtapas());
        return "dashboard/index";
    }
}