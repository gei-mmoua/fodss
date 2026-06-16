package com.gei.saccounty.web;

import com.gei.saccounty.service.GageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/service/gages")
public class GageController {

    private final GageService gageService;

    public GageController(GageService gageService) { this.gageService = gageService; }

    @GetMapping("/{id}/series")
    public ResponseEntity<List<Double>> series(@PathVariable Long id, @RequestParam(required = false) String from, @RequestParam(required = false) String to) {
        var values = gageService.getRecentValues(id);
        return ResponseEntity.ok(values);
    }
}
