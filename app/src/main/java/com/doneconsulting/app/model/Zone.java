
package com.doneconsulting.app.model;

public class Zone {

    private String id;
    private String departmentId;
    private String name;
    private String description;
    private boolean active;

    // Required by Firestore
    public Zone() {
    }

    public Zone(String id, String departmentId,
                String name, String description,
                boolean active) {

        this.id = id;
        this.departmentId = departmentId;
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

    public String getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(String departmentId) {
        this.departmentId = departmentId;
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
