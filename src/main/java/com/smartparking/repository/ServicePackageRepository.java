package com.smartparking.repository;

import com.smartparking.model.ServiceCategory;
import com.smartparking.model.ServicePackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ServicePackageRepository extends JpaRepository<ServicePackage, Long> {

    List<ServicePackage> findByActiveTrueOrderByPriceAsc();

    List<ServicePackage> findByCategoryAndActiveTrue(ServiceCategory category);

    Optional<ServicePackage> findByCode(String code);
}
