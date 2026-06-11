package nl.inholland.exam.odunayo_ajakaye.repository;

import nl.inholland.exam.odunayo_ajakaye.entity.Taxi;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaxiRepository extends JpaRepository<Taxi, Long> {
    @Override
    @EntityGraph(attributePaths = {"driver", "rides"})
    List<Taxi> findAll();
}
