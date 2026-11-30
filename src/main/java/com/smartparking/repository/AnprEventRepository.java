package com.smartparking.repository;

import com.smartparking.model.AnprEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnprEventRepository extends JpaRepository<AnprEvent, Long> {

    List<AnprEvent> findTop15ByOrderByTimestampDesc();
}
