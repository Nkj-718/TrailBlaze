
// UserExperience.java
package com.trailblaze.backend.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "user_experiences")
public class UserExperience {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "experience_id")
    private UUID experienceId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 200)
    private String organization;

    @Column(nullable = false, length = 150)
    private String role;

    @Column(name = "employment_type", length = 50)
    private String employmentType;

    @Column(length = 150)
    private String location;

    private LocalDate startDate;
    private LocalDate endDate;

    @Column(nullable = false)
    private boolean currentlyWorking;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        createdAt = updatedAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getExperienceId() { return experienceId; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getOrganization() { return organization; }
    public void setOrganization(String value) { organization = value; }
    public String getRole() { return role; }
    public void setRole(String value) { role = value; }
    public String getEmploymentType() { return employmentType; }
    public void setEmploymentType(String value) { employmentType = value; }
    public String getLocation() { return location; }
    public void setLocation(String value) { location = value; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate value) { startDate = value; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate value) { endDate = value; }
    public boolean isCurrentlyWorking() { return currentlyWorking; }
    public void setCurrentlyWorking(boolean value) { currentlyWorking = value; }
    public String getDescription() { return description; }
    public void setDescription(String value) { description = value; }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
    
    public Instant getUpdatedAt() {
        return updatedAt;
    }

}
