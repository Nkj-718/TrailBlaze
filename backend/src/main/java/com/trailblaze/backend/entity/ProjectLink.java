
// ProjectLink.java
package com.trailblaze.backend.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "project_links")
public class ProjectLink {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "project_link_id")
    private UUID projectLinkId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private UserProject project;

    @Column(name = "link_type", nullable = false, length = 40)
    private String linkType;

    @Column(length = 100)
    private String label;

    @Column(nullable = false, length = 1000)
    private String url;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }

    public UUID getProjectLinkId() { return projectLinkId; }
    public UserProject getProject() { return project; }
    public void setProject(UserProject value) { project = value; }
    public String getLinkType() { return linkType; }
    public void setLinkType(String value) { linkType = value; }
    public String getLabel() { return label; }
    public void setLabel(String value) { label = value; }
    public String getUrl() { return url; }
    public void setUrl(String value) { url = value; }

    public Instant getCreatedAt() {
        return createdAt;
    }

}
