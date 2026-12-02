package com.votesystem.model;

import jakarta.persistence.*;

@Entity
@Table(name = "candidates")
public class Candidate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "position_id", nullable = false)
    private Position position;

    @Column(nullable = false, length = 50)
    private String firstname;

    @Column(nullable = false, length = 50)
    private String lastname;

    @Column(length = 255)
    private String photo;

    @Column(columnDefinition = "TEXT")
    private String platform;

    @Column(length = 255)
    private String symbol;

    @Column(name = "organization", length = 100)
    private String organization;

    public Candidate() {}

    public Candidate(Position position, String firstname, String lastname, String photo, String platform, String symbol) {
        this.position = position;
        this.firstname = firstname;
        this.lastname = lastname;
        this.photo = photo;
        this.platform = platform;
        this.symbol = symbol;
        if (position != null && position.getTargetOrganization() != null && !position.getTargetOrganization().isBlank() && !"ALL".equalsIgnoreCase(position.getTargetOrganization())) {
            this.organization = position.getTargetOrganization().trim();
        } else {
            this.organization = "General";
        }
    }

    public Candidate(Position position, String firstname, String lastname, String photo, String platform, String symbol, String organization) {
        this.position = position;
        this.firstname = firstname;
        this.lastname = lastname;
        this.photo = photo;
        this.platform = platform;
        this.symbol = symbol;
        if (organization != null && !organization.isBlank()) {
            this.organization = organization.trim();
        } else if (position != null && position.getTargetOrganization() != null && !position.getTargetOrganization().isBlank() && !"ALL".equalsIgnoreCase(position.getTargetOrganization())) {
            this.organization = position.getTargetOrganization().trim();
        } else {
            this.organization = "General";
        }
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Position getPosition() {
        return position;
    }

    public void setPosition(Position position) {
        this.position = position;
    }

    public String getFirstname() {
        return firstname;
    }

    public void setFirstname(String firstname) {
        this.firstname = firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public String getOrganization() {
        if (organization != null && !organization.isBlank()) {
            return organization;
        }
        if (position != null && position.getTargetOrganization() != null && !position.getTargetOrganization().isBlank() && !"ALL".equalsIgnoreCase(position.getTargetOrganization())) {
            return position.getTargetOrganization();
        }
        return "General";
    }

    public void setOrganization(String organization) {
        this.organization = (organization != null && !organization.isBlank()) ? organization.trim() : null;
    }

    public String getOrganizationBadgeClass() {
        String org = getOrganization();
        if ("General".equalsIgnoreCase(org) || "ALL".equalsIgnoreCase(org)) return "bg-secondary text-white";
        return "bg-primary text-white";
    }

    public String getFullName() {
        return firstname + " " + lastname;
    }
}
