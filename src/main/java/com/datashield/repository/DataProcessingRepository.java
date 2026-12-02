package com.datashield.repository;

import com.datashield.entity.DataProcessing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DataProcessingRepository extends JpaRepository<DataProcessing, Long> {

    List<DataProcessing> findAllByOrderByCreatedAtDesc();

    long countByMaskingApplied(Boolean maskingApplied);

    long countByDataType(String dataType);
}
