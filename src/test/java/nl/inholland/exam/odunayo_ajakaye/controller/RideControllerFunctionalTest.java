package nl.inholland.exam.odunayo_ajakaye.controller;

import nl.inholland.exam.odunayo_ajakaye.entity.Driver;
import nl.inholland.exam.odunayo_ajakaye.entity.Ride;
import nl.inholland.exam.odunayo_ajakaye.entity.Taxi;
import nl.inholland.exam.odunayo_ajakaye.enums.RideStatus;
import nl.inholland.exam.odunayo_ajakaye.repository.DriverRepository;
import nl.inholland.exam.odunayo_ajakaye.repository.RideRepository;
import nl.inholland.exam.odunayo_ajakaye.repository.TaxiRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RideControllerFunctionalTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TaxiRepository taxiRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private RideRepository rideRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void createRide_withAssignedDriver_persistsAndReturnsCreatedRide() throws Exception {
        Taxi taxi = saveTaxiWithDriver();

        Map<String, Object> request = rideRequest(taxi.getId(), RideStatus.REQUESTED);

        mockMvc.perform(post("/rides")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.pickupLocation").value("Haarlem Station"))
                .andExpect(jsonPath("$.dropoffLocation").value("Inholland Haarlem"))
                .andExpect(jsonPath("$.status").value("REQUESTED"))
                .andExpect(jsonPath("$.taxi.id").value(taxi.getId()));
    }

    @Test
    void createRide_whenTaxiHasNoDriver_returnsBadRequest() throws Exception {
        Taxi taxi = saveTaxi();

        mockMvc.perform(post("/rides")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rideRequest(taxi.getId(), RideStatus.REQUESTED))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Taxi must have a driver assigned"));
    }

    @Test
    void createRide_whenStatusIsNotRequested_returnsBadRequest() throws Exception {
        Taxi taxi = saveTaxiWithDriver();

        mockMvc.perform(post("/rides")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rideRequest(taxi.getId(), RideStatus.IN_PROGRESS))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Ride status must be REQUESTED on creation"));
    }

    @Test
    void createRide_whenTaxiAlreadyHasRequestedRide_returnsBadRequest() throws Exception {
        Taxi taxi = saveTaxiWithDriver();

        Ride existingRide = new Ride();
        existingRide.setPickupLocation("Amsterdam");
        existingRide.setDropoffLocation("Schiphol");
        existingRide.setPickupDateTime(LocalDateTime.now().plusHours(2));
        existingRide.setStatus(RideStatus.REQUESTED);
        existingRide.setTaxi(taxi);
        rideRepository.save(existingRide);

        mockMvc.perform(post("/rides")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rideRequest(taxi.getId(), RideStatus.REQUESTED))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Taxi already has a requested ride"));
    }

    private Map<String, Object> rideRequest(long taxiId, RideStatus status) {
        Map<String, Object> request = new HashMap<>();
        request.put("pickupLocation", "Haarlem Station");
        request.put("dropoffLocation", "Inholland Haarlem");
        request.put("taxiId", taxiId);
        request.put("pickupDateTime", LocalDateTime.now().plusHours(1).toString());
        request.put("status", status.name());
        return request;
    }

    private Taxi saveTaxiWithDriver() {
        Taxi taxi = saveTaxi();

        Driver driver = new Driver();
        driver.setName("Driver " + taxi.getId());
        driver.setLicenseNumber("LIC-" + taxi.getId());
        driver.setPasswordHash(passwordEncoder.encode("password"));
        driver.setTaxi(taxi);
        driverRepository.save(driver);
        taxi.setDriver(driver);

        return taxi;
    }

    private Taxi saveTaxi() {
        Taxi taxi = new Taxi();
        taxi.setLicensePlate("TX-" + System.nanoTime());
        taxi.setModel("Toyota Prius");
        taxi.setPassengerCapacity(4);
        return taxiRepository.save(taxi);
    }
}
