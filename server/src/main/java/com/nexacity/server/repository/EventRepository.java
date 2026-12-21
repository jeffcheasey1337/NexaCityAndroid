package com.nexacity.server.repository;
import com.nexacity.server.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByIsPublishedTrue();
    List<Event> findByTypeAndIsPublishedTrue(String type);
}