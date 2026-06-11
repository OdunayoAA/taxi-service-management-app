package nl.inholland.exam.odunayo_ajakaye.service;

import nl.inholland.exam.odunayo_ajakaye.dto.DriverRequestDto;
import nl.inholland.exam.odunayo_ajakaye.entity.Driver;
import nl.inholland.exam.odunayo_ajakaye.entity.Taxi;
import nl.inholland.exam.odunayo_ajakaye.exception.ResourceNotFoundException;
import nl.inholland.exam.odunayo_ajakaye.repository.DriverRepository;
import nl.inholland.exam.odunayo_ajakaye.repository.TaxiRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DriverService implements UserDetailsService {
    private final DriverRepository driverRepository;
    private final TaxiRepository taxiRepository;
    private final PasswordEncoder passwordEncoder;

    public DriverService(
            DriverRepository driverRepository,
            TaxiRepository taxiRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.driverRepository = driverRepository;
        this.taxiRepository = taxiRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Driver create(DriverRequestDto request) {
        Taxi taxi = taxiRepository.findById(request.taxiId())
                .orElseThrow(() -> new ResourceNotFoundException("Taxi not found"));

        if (taxi.getDriver() != null) {
            throw new IllegalArgumentException("Taxi already has a driver assigned");
        }

        Driver driver = new Driver();
        driver.setName(request.name());
        driver.setLicenseNumber(request.licenseNumber());
        driver.setPasswordHash(passwordEncoder.encode(request.password()));
        driver.setTaxi(taxi);
        Driver savedDriver = driverRepository.save(driver);
        taxi.setDriver(savedDriver);
        return savedDriver;
    }

    @Transactional(readOnly = true)
    public Driver findByName(String name) {
        return driverRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found"));
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Driver driver = driverRepository.findByName(username)
                .orElseThrow(() -> new UsernameNotFoundException("Driver not found"));

        return new User(
                driver.getName(),
                driver.getPasswordHash(),
                List.of(new SimpleGrantedAuthority("ROLE_DRIVER"))
        );
    }
}
