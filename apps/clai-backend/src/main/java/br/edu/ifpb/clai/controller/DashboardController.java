package br.edu.ifpb.clai.controller;

import br.edu.ifpb.clai.model.dto.DashboardMetricasResponse;
import br.edu.ifpb.clai.service.DashboardService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/dashboard", version = "1")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/metricas")
    public ResponseEntity<DashboardMetricasResponse> buscarMetricas() {
        DashboardMetricasResponse response = dashboardService.buscarMetricas();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/alertas")
    public ResponseEntity<Page<DashboardMetricasResponse.AlertaEvasaoResponse>> listarAlertas(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(dashboardService.listarAlertas(pageable));
    }
}