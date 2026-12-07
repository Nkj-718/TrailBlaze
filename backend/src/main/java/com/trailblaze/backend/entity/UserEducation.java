
// UserEducation.java
package com.trailblaze.backend.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "user_education")
public class UserEducation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "education_id")
    private UUID educationId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 200)
    private String institution;

    @Column(nullable = false, length = 150)
    private String qualification;

    @Column(name = "field_of_study", length = 150)
    private String fieldOfStudy;

    private LocalDate startDate;
    private LocalDate endDate;

    @Column(nullable = false)
    private boolean currentlyStudying;

    @Column(length = 50)
    private String grade;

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

    public UUID getEducationId() { return educationId; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public String getInstitution() { return institution; }
    public void setInstitution(String value) { institution = value; }
    public String getQualification() { return qualification; }
    public void setQualification(String value) { qualification = value; }
    public String getFieldOfStudy() { return fieldOfStudy; }
    public void setFieldOfStudy(String value) { fieldOfStudy = value; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate value) { startDate = value; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate value) { endDate = value; }
    public boolean isCurrentlyStudying() { return currentlyStudying; }
    public void setCurrentlyStudying(boolean value) { currentlyStudying = value; }
    public String getGrade() { return grade; }
    public void setGrade(String value) { grade = value; }
    public String getDescription() { return description; }
    public void setDescription(String value) { description = value; }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

}
