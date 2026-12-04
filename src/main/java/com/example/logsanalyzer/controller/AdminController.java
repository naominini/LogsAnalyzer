
package com.example.logsanalyzer.controller;

import com.example.logsanalyzer.dto.UserDto;
import com.example.logsanalyzer.service.AdminService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService service;

    public AdminController(AdminService service) {
        this.service = service;
    }

    @GetMapping("/users")
    public List<UserDto> totiUtilizatorii() {
        return service.totiUtilizatorii();
    }

    @PutMapping("/users/{id}/status")
    public UserDto schimbaStatusUtilizator(@PathVariable Long id) {
        return service.schimbaStatusUtilizator(id);
    }

    @PutMapping("/users/{id}/role")
    public UserDto schimbaRolUtilizator(
            @PathVariable Long id,
            @RequestBody String rol
    ) {
        return service.schimbaRolUtilizator(id, rol);
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void stergeUtilizator(@PathVariable Long id) {
        service.stergeUtilizator(id);
    }

    @GetMapping("/statistics")
    public Map<String, Long> statisticiGenerale() {
        return service.statisticiGenerale();
    }
}
