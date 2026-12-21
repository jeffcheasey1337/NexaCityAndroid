package com.nexacity.server.repository;
import com.nexacity.server.entity.TaxiRide;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface TaxiRideRepository extends JpaRepository<TaxiRide, Long> {
    List<TaxiRide> findByUserIdOrderByCreatedAtDesc(Long userId);
    Optional<TaxiRide> findFirstByDriverIdAndStatusNot(Long driverId, String status);
}