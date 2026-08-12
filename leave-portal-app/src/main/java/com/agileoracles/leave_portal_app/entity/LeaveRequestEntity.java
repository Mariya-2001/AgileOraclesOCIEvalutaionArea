package com.agileoracles.leave_portal_app.entity;

import jakarta.persistence.Basic;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;

@Entity
@Table(name = "leave_requests")
public class LeaveRequestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
            name = "authenticated_user",
            nullable = false,
            length = 320
    )
    private String authenticatedUser;

    @Column(
            name = "original_file_name",
            nullable = false,
            length = 255
    )
    private String originalFileName;

    @Column(name = "content_type", length = 100)
    private String contentType;

    @Column(name = "file_size", nullable = false)
    private long fileSize;

    @Column(
            name = "leave_category",
            length = 50
    )
    private String leaveCategory;

    @Column(name = "matched_keywords", length = 1000)
    private String matchedKeywords;

    @Column(name = "upload_timestamp", nullable = false)
    private OffsetDateTime uploadTimestamp;

    @Lob
    @Basic(fetch = FetchType.LAZY)
    @Column(name = "file_data", nullable = false)
    private byte[] fileData;

    @Column(name = "oci_object_name", length = 1000)
    private String ociObjectName;

    @Column(name = "oci_object_id", length = 1000)
    private String ociObjectId;

    @Column(name = "reason_for_leave", length = 4000)
    private String reasonForLeave;


    public LeaveRequestEntity() {
    }

    public Long getId() {
        return id;
    }

    public String getAuthenticatedUser() {
        return authenticatedUser;
    }

    public void setAuthenticatedUser(String authenticatedUser) {
        this.authenticatedUser = authenticatedUser;
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public void setOriginalFileName(String originalFileName) {
        this.originalFileName = originalFileName;
    }

    public String getContentType() {
        return contentType;
    }

    public void setContentType(String contentType) {
        this.contentType = contentType;
    }

    public long getFileSize() {
        return fileSize;
    }

    public void setFileSize(long fileSize) {
        this.fileSize = fileSize;
    }

    public String getLeaveCategory() {
        return leaveCategory;
    }

    public void setLeaveCategory(String leaveCategory) {
        this.leaveCategory = leaveCategory;
    }

    public String getMatchedKeywords() {
        return matchedKeywords;
    }

    public void setMatchedKeywords(String matchedKeywords) {
        this.matchedKeywords = matchedKeywords;
    }

    public OffsetDateTime getUploadTimestamp() {
        return uploadTimestamp;
    }

    public void setUploadTimestamp(OffsetDateTime uploadTimestamp) {
        this.uploadTimestamp = uploadTimestamp;
    }

    public byte[] getFileData() {
        return fileData;
    }

    public void setFileData(byte[] fileData) {
        this.fileData = fileData;
    }

    public String getOciObjectName() {
        return ociObjectName;
    }

    public void setOciObjectName(String ociObjectName) {
        this.ociObjectName = ociObjectName;
    }

    public String getOciObjectId() {
        return ociObjectId;
    }

    public void setOciObjectId(String ociObjectId) {
        this.ociObjectId = ociObjectId;
    }

    public String getReasonForLeave() {return reasonForLeave;}

    public void setReasonForLeave(String reasonForLeave) {this.reasonForLeave = reasonForLeave;}
}