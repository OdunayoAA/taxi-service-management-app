package nl.inholland.exam.odunayo_ajakaye.repository;

import nl.inholland.exam.odunayo_ajakaye.entity.Driver;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DriverRepository extends JpaRepository<Driver, Long> {
    Optional<Driver> findByName(String name);
}
