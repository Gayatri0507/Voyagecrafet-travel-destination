package com.voyagecraft.packageservice;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface TravelPackageRepository
        extends JpaRepository<TravelPackage, Long> {

    @Modifying
    @Transactional
    @Query("""
        UPDATE TravelPackage p
        SET p.availability = p.availability - 1
        WHERE p.packageId = :id
          AND p.availability > 0
    """)
    int reservePackage(@Param("id") Long id);
}