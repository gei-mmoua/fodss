package com.gei.saccounty.web;

import com.gei.saccounty.domain.Document;
import com.gei.saccounty.domain.Incident;
import com.gei.saccounty.service.IncidentService;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

@RestController
@RequestMapping("/service/incidents")
public class IncidentController {

    private final IncidentService incidentService;

    public IncidentController(IncidentService incidentService) { this.incidentService = incidentService; }

    @PostMapping
    public ResponseEntity<Incident> createIncident(@RequestBody Incident incident) {
        Incident created = incidentService.createIncident(incident);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getIncident(@PathVariable Long id) {
        Optional<Incident> inc = incidentService.getIncident(id);
        return inc.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/attachments")
    public ResponseEntity<?> uploadAttachment(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException {
        Document doc = incidentService.uploadAttachment(id, file);
        return ResponseEntity.ok(doc);
    }

    @GetMapping("/{id}/attachments/{aid}")
    public ResponseEntity<Resource> downloadAttachment(@PathVariable Long id, @PathVariable Long aid) {
        Optional<Document> doc = incidentService.getAttachment(aid);
        if (doc.isEmpty()) return ResponseEntity.notFound().build();
        Document d = doc.get();
        ByteArrayResource resource = new ByteArrayResource(d.getFileContent());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + d.getFileName() + "\"")
                .contentType(MediaType.parseMediaType(d.getMimeType() == null ? MediaType.APPLICATION_OCTET_STREAM_VALUE : d.getMimeType()))
                .body(resource);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> softDelete(@PathVariable Long id) {
        incidentService.softDeleteIncident(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateIncident(@PathVariable Long id, @RequestBody Incident update) {
        Optional<Incident> existing = incidentService.getIncident(id);
        if (existing.isEmpty()) return ResponseEntity.notFound().build();
        Incident inc = existing.get();
        inc.setTitle(update.getTitle());
        inc.setDescription(update.getDescription());
        inc.setLatitude(update.getLatitude());
        inc.setLongitude(update.getLongitude());
        incidentService.createIncident(inc);
        return ResponseEntity.ok(inc);
    }
}
