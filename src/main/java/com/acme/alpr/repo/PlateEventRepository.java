package com.acme.alpr.repo;

import com.acme.alpr.domain.PlateEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface PlateEventRepository extends JpaRepository<PlateEvent, Long> {
    List<PlateEvent> findByPlateOrderByTimestampDesc(String plate);

    List<PlateEvent> findByTimestampBetweenOrderByTimestampDesc(OffsetDateTime from, OffsetDateTime to);

    @Query("select p from PlateEvent p where p.plate = :plate and p.timestamp >= :since order by p.timestamp desc")
    List<PlateEvent> findRecentByPlate(@Param("plate") String plate, @Param("since") OffsetDateTime since);
}

