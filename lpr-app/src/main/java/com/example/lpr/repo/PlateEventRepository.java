package com.example.lpr.repo;

import com.example.lpr.domain.PlateEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlateEventRepository extends JpaRepository<PlateEvent, Long> {
    List<PlateEvent> findByPlateOrderByEventTimeAsc(String plate);
}

