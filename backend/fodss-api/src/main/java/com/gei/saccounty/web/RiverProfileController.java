package com.gei.saccounty.web;

import com.gei.saccounty.domain.RiverProfile;
import com.gei.saccounty.repository.RiverProfileRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/service/river-profiles")
public class RiverProfileController {

    private final RiverProfileRepository repo;

    public RiverProfileController(RiverProfileRepository repo) { this.repo = repo; }

    @GetMapping("/{id}")
    public ResponseEntity<RiverProfile> getProfile(@PathVariable Long id) {
        Optional<RiverProfile> rp = repo.findById(id);
        return rp.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }
}
