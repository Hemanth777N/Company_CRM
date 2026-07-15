package com.companycrm.repository;

import com.companycrm.entity.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Long> {

    List<Reminder> findByReminderDate(LocalDate reminderDate);

    @Query("SELECT r FROM Reminder r " +
           "JOIN FETCH r.hrContact h " +
           "JOIN FETCH h.company c " +
           "WHERE r.reminderDate = :currentDate " +
           "AND r.createdBy.id = :userId " +
           "ORDER BY r.reminderTime ASC")
    List<Reminder> findCallingListForDateAndUser(@Param("currentDate") LocalDate currentDate, @Param("userId") Long userId);

}