
package com.doneconsulting.app.model;

public class Department {

    private String id;
    private String factoryId;
    private String name;
    private String description;
    private boolean active;

    // Empty constructor required by Firestore
    public Department() {
    }

    public Department(String id, String factoryId,
                      String name, String description,
                      boolean active) {

        this.id = id;
        this.factoryId = factoryId;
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

    public String getFactoryId() {
        return factoryId;
    }

    public void setFactoryId(String factoryId) {
        this.factoryId = factoryId;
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
