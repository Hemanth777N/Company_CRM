package com.companycrm.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "reminders", indexes = {
        @Index(name = "idx_hr_contact_id_reminder", columnList = "hr_contact_id"),
        @Index(name = "idx_user_id_reminder", columnList = "user_id")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Reminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "hr_contact_id", nullable = false)
    private HrContact hrContact;

    @Column(nullable = false)
    private LocalDate reminderDate;
    
    @Column(nullable = false)
    private LocalTime reminderTime;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String reminderNote;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User createdBy;

    @Column(updatable = false)
    @Builder.Default
    private Long createdAt = System.currentTimeMillis();

}