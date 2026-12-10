
package com.doneconsulting.app.model;

public class CleaningLocation {

    private String id;
    private String zoneId;
    private String name;
    private String description;
    private boolean active;

    // Empty constructor required by Firestore
    public CleaningLocation() {
    }

    // Constructor
    public CleaningLocation(
            String id,
            String zoneId,
            String name,
            String description,
            boolean active) {

        this.id = id;
        this.zoneId = zoneId;
        this.name = name;
        this.description = description;
        this.active = active;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getZoneId() {
        return zoneId;
    }

    public void setZoneId(String zoneId) {
        this.zoneId = zoneId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
