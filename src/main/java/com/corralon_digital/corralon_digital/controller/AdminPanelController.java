package com.corralon_digital.corralon_digital.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.corralon_digital.corralon_digital.dto.admin.AdminPanelResponse;
import com.corralon_digital.corralon_digital.services.AdminPanelService;

@RestController
@RequestMapping("/admin/panel")
public class AdminPanelController {
    private final AdminPanelService service;

    public AdminPanelController(AdminPanelService service) {
        this.service = service;
    }

    @GetMapping("/resumen")
    public AdminPanelResponse resumen() {
        return service.resumen();
    }
}
