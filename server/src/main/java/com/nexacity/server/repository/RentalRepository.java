package com.nexacity.server.repository;
import com.nexacity.server.entity.Rental;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface RentalRepository extends JpaRepository<Rental, Long> {
    List<Rental> findByIsAvailableTrue();
    List<Rental> findByTypeAndIsAvailableTrue(String type);
}