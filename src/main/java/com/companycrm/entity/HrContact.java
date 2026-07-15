package com.companycrm.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "hr_contacts", indexes = {
        @Index(name = "idx_company_id", columnList = "company_id"),
        @Index(name = "idx_email", columnList = "email")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrContact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String hrName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String mobile;
    
    @Column
    private String alternateMobile;
    
    @Column
    private String linkedin;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    @Column(updatable = false)
    @Builder.Default
    private Long createdAt = System.currentTimeMillis();

    @Column
    @Builder.Default
    private Long updatedAt = System.currentTimeMillis();

    // Many-to-One relationship with Company
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User createdBy;

    // One-to-Many relationship with HrUpdate
    @OneToMany(mappedBy = "hrContact", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<HrUpdate> hrUpdates = new HashSet<>();

    // One-to-Many relationship with Reminder
    @OneToMany(mappedBy = "hrContact", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Builder.Default
    private Set<Reminder> reminders = new HashSet<>();

    @PreUpdate
    protected void onUpdate() {
        updatedAt = System.currentTimeMillis();
    }
}