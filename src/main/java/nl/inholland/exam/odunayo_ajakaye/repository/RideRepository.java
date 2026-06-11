package nl.inholland.exam.odunayo_ajakaye.repository;

import nl.inholland.exam.odunayo_ajakaye.entity.Ride;
import nl.inholland.exam.odunayo_ajakaye.enums.RideStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RideRepository extends JpaRepository<Ride, Long> {
    @Override
    @EntityGraph(attributePaths = "taxi")
    List<Ride> findAll();

    @Override
    @EntityGraph(attributePaths = "taxi")
    Optional<Ride> findById(Long id);

    @EntityGraph(attributePaths = "taxi")
    List<Ride> findByStatus(RideStatus status);

    @EntityGraph(attributePaths = "taxi")
    List<Ride> findByTaxiId(long taxiId);

    @EntityGraph(attributePaths = "taxi")
    List<Ride> findByStatusAndTaxiId(RideStatus status, long taxiId);

    boolean existsByTaxiIdAndStatus(long taxiId, RideStatus status);
}
