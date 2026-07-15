package com.companycrm.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "hr_updates", indexes = {
        @Index(name = "idx_hr_contact_id", columnList = "hr_contact_id"),
        @Index(name = "idx_user_id", columnList = "user_id"),
        @Index(name = "idx_company_id", columnList = "company_id")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HrUpdate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String updateText;

    @Column(updatable = false)
    @Builder.Default
    private Long timestamp = System.currentTimeMillis();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hr_contact_id", nullable = false)
    private HrContact hrContact;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User createdBy;

}