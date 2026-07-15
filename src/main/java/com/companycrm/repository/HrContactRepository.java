package com.companycrm.repository;

import com.companycrm.entity.HrContact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HrContactRepository extends JpaRepository<HrContact, Long> {

    Optional<HrContact> findByEmail(String email);

    List<HrContact> findByCompanyId(Long companyId);

    @Query(value = "SELECT h.* FROM hr_contacts h JOIN companies c ON h.company_id = c.id " +
            "WHERE h.hr_name ILIKE %:keyword% " +
            "OR h.email ILIKE %:keyword% " +
            "OR h.mobile ILIKE %:keyword% " +
            "OR h.alternate_mobile ILIKE %:keyword% " +
            "OR c.name ILIKE %:keyword%", nativeQuery = true)
    List<HrContact> searchHrContacts(@Param("keyword") String keyword);
    
}