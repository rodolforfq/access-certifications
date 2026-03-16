package com.vaadin.starter.skeleton.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "access-certification")
public class AccessCertification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;

    private String uploader;

    @Lob
    @Column(columnDefinition = "BLOB")
    private byte[] fileContent;

    private String contentType;

    private LocalDateTime uploadedAt;

    @Enumerated(EnumType.STRING)
    private AccessCertificationStatus status = AccessCertificationStatus.PENDING;

    private String reason;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getUploader() {
        return uploader;
    }

    public void setUploader(String uploader) {
        this.uploader = uploader;
    }

    public byte[] getFileContent() {
        return fileContent;
    }

    public void setFileContent(byte[] fileContent) {
        this.fileContent = fileContent;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public AccessCertificationStatus getStatus() {
        return status;
    }

    public void setStatus(AccessCertificationStatus status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
