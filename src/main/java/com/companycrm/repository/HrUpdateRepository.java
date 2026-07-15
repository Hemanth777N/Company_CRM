package com.companycrm.repository;

import com.companycrm.entity.HrUpdate;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HrUpdateRepository extends JpaRepository<HrUpdate, Long> {

    List<HrUpdate> findAllByOrderByTimestampDesc();
    
    List<HrUpdate> findByCompanyIdOrderByTimestampDesc(Long companyId);

    List<HrUpdate> findByHrContactIdOrderByTimestampDesc(Long hrContactId);
    
    List<HrUpdate> findAllByOrderByTimestampDesc(Pageable pageable);

    @Query("SELECT u FROM HrUpdate u " +
           "WHERE u.createdBy.id = :userId " +
           "AND u.timestamp >= :startOfDay " +
           "AND u.timestamp <= :endOfDay " +
           "ORDER BY u.timestamp DESC")
    List<HrUpdate> findTodaysUpdatesByUser(@Param("userId") Long userId, 
                                           @Param("startOfDay") Long startOfDay, 
                                           @Param("endOfDay") Long endOfDay);
}