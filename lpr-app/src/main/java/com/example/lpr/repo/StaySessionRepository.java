package com.example.lpr.repo;

import com.example.lpr.domain.StaySession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StaySessionRepository extends JpaRepository<StaySession, Long> {
    List<StaySession> findByOpenTrueOrderByArrivalTimeAsc();
    Optional<StaySession> findTopByPlateAndOpenTrueOrderByArrivalTimeAsc(String plate);
    List<StaySession> findByPlateOrderByArrivalTimeDesc(String plate);
}

