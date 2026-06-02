package com.example.it211_session08_bai2.repository;

import com.example.it211_session08_bai2.entity.Flight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface FlightRepository extends JpaRepository<Flight, Long> {
    Optional<Flight> findByFlightNumber(String flightNumber);

    @Modifying
    @Transactional
    @Query("UPDATE Flight f SET f.availableSeats = f.availableSeats - 1 WHERE f.id = :id AND f.availableSeats > 0")
    int decrementSeat(@Param("id") Long id);

    @Query(value = "SELECT TIMESTAMPDIFF(HOUR, NOW(), f.departure_time) FROM flights f WHERE f.id = :id",
            nativeQuery = true)
    Optional<Long> hoursUntilDeparture(@Param("id") Long id);
}