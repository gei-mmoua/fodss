package com.gei.saccounty.service;

import com.gei.saccounty.domain.Document;
import com.gei.saccounty.domain.Incident;
import com.gei.saccounty.repository.DocumentRepository;
import com.gei.saccounty.repository.IncidentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.Optional;

@Service
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final DocumentRepository documentRepository;

    public IncidentService(IncidentRepository incidentRepository, DocumentRepository documentRepository) {
        this.incidentRepository = incidentRepository;
        this.documentRepository = documentRepository;
    }

    public Incident createIncident(Incident incident) {
        incident.setCreatedAt(Instant.now());
        return incidentRepository.save(incident);
    }

    public Optional<Incident> getIncident(Long id) {
        return incidentRepository.findById(id);
    }

    @Transactional
    public Document uploadAttachment(Long incidentId, MultipartFile file) throws IOException {
        var incidentOpt = incidentRepository.findById(incidentId);
        if (incidentOpt.isEmpty()) throw new IllegalArgumentException("Incident not found");
        Document doc = new Document();
        doc.setFileName(file.getOriginalFilename());
        doc.setMimeType(file.getContentType());
        doc.setFileSize(file.getSize());
        doc.setFileContent(file.getBytes());
        doc.setCreatedAt(Instant.now());
        Document saved = documentRepository.save(doc);
        return saved;
    }

    public Optional<Document> getAttachment(Long id) {
        return documentRepository.findById(id);
    }

    @Transactional
    public void softDeleteIncident(Long id) {
        incidentRepository.findById(id).ifPresent(inc -> {
            inc.setDisabled(1);
            incidentRepository.save(inc);
        });
    }
}
