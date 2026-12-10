
package com.doneconsulting.app.model;

public class CorrectiveRequest {

    private String id;
    private String inspectionId;
    private String locationId;
    private String supervisorId;

    private String status;
    private String comment;

    private String gouvernanteId;
    private String correctionComment;

    private String beforePhotoUrl;
    private String afterPhotoUrl;

    private long createdAt;
    private long deadlineAt;
    private long correctedAt;
    private long validatedAt;

    // Required by Firebase Firestore
    public CorrectiveRequest() {
    }

    public CorrectiveRequest(
            String id,
            String inspectionId,
            String locationId,
            String supervisorId,
            String comment,
            long createdAt) {

        this.id = id;
        this.inspectionId = inspectionId;
        this.locationId = locationId;
        this.supervisorId = supervisorId;
        this.comment = comment;

        this.status = "PENDING";

        this.gouvernanteId = "";
        this.correctionComment = "";

        this.beforePhotoUrl = "";
        this.afterPhotoUrl = "";

        this.createdAt = createdAt;
        this.deadlineAt = createdAt + (30 * 60 * 1000L);

        this.correctedAt = 0;
        this.validatedAt = 0;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getInspectionId() {
        return inspectionId;
    }

    public void setInspectionId(String inspectionId) {
        this.inspectionId = inspectionId;
    }

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    public String getSupervisorId() {
        return supervisorId;
    }

    public void setSupervisorId(String supervisorId) {
        this.supervisorId = supervisorId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public String getGouvernanteId() {
        return gouvernanteId;
    }

    public void setGouvernanteId(String gouvernanteId) {
        this.gouvernanteId = gouvernanteId;
    }

    public String getCorrectionComment() {
        return correctionComment;
    }

    public void setCorrectionComment(String correctionComment) {
        this.correctionComment = correctionComment;
    }

    public String getBeforePhotoUrl() {
        return beforePhotoUrl;
    }

    public void setBeforePhotoUrl(String beforePhotoUrl) {
        this.beforePhotoUrl = beforePhotoUrl;
    }

    public String getAfterPhotoUrl() {
        return afterPhotoUrl;
    }

    public void setAfterPhotoUrl(String afterPhotoUrl) {
        this.afterPhotoUrl = afterPhotoUrl;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getDeadlineAt() {
        return deadlineAt;
    }

    public void setDeadlineAt(long deadlineAt) {
        this.deadlineAt = deadlineAt;
    }

    public long getCorrectedAt() {
        return correctedAt;
    }

    public void setCorrectedAt(long correctedAt) {
        this.correctedAt = correctedAt;
    }

    public long getValidatedAt() {
        return validatedAt;
    }

    public void setValidatedAt(long validatedAt) {
        this.validatedAt = validatedAt;
    }
}
