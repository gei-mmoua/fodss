package com.gei.saccounty.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "SACCOUNTY_DOCUMENT")
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "DOCUMENT_ID")
    private Long id;

    @Column(name = "FILE_NAME")
    private String fileName;

    @Column(name = "MIME_TYPE")
    private String mimeType;

    @Lob
    @Column(name = "FILE_CONTENT")
    private byte[] fileContent;

    @Column(name = "FILE_SIZE")
    private Long fileSize;

    @Column(name = "CREATED_DT")
    private Instant createdAt;

    public Document() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public String getMimeType() { return mimeType; }
    public void setMimeType(String mimeType) { this.mimeType = mimeType; }
    public byte[] getFileContent() { return fileContent; }
    public void setFileContent(byte[] fileContent) { this.fileContent = fileContent; }
    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
