
package com.doneconsulting.app.model;

public class Inspection {

    private String id;
    private String locationId;
    private String supervisorId;

    private String sol;
    private String vitres;
    private String poubelle;
    private String poussiere;

    private String status;
    private String comment;
    private long timestamp;

    // Required by Firebase Firestore
    public Inspection() {
    }

    public Inspection(
            String id,
            String locationId,
            String supervisorId,
            String sol,
            String vitres,
            String poubelle,
            String poussiere,
            String status,
            String comment,
            long timestamp) {

        this.id = id;
        this.locationId = locationId;
        this.supervisorId = supervisorId;
        this.sol = sol;
        this.vitres = vitres;
        this.poubelle = poubelle;
        this.poussiere = poussiere;
        this.status = status;
        this.comment = comment;
        this.timestamp = timestamp;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getSol() {
        return sol;
    }

    public void setSol(String sol) {
        this.sol = sol;
    }

    public String getVitres() {
        return vitres;
    }

    public void setVitres(String vitres) {
        this.vitres = vitres;
    }

    public String getPoubelle() {
        return poubelle;
    }

    public void setPoubelle(String poubelle) {
        this.poubelle = poubelle;
    }

    public String getPoussiere() {
        return poussiere;
    }

    public void setPoussiere(String poussiere) {
        this.poussiere = poussiere;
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

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
