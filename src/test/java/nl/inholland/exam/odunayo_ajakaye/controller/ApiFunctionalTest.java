package nl.inholland.exam.odunayo_ajakaye.controller;

import nl.inholland.exam.odunayo_ajakaye.entity.Driver;
import nl.inholland.exam.odunayo_ajakaye.entity.Ride;
import nl.inholland.exam.odunayo_ajakaye.entity.Taxi;
import nl.inholland.exam.odunayo_ajakaye.enums.RideStatus;
import nl.inholland.exam.odunayo_ajakaye.repository.DriverRepository;
import nl.inholland.exam.odunayo_ajakaye.repository.RideRepository;
import nl.inholland.exam.odunayo_ajakaye.repository.TaxiRepository;
import nl.inholland.exam.odunayo_ajakaye.service.JwtService;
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

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiFunctionalTest {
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

    @Autowired
    private JwtService jwtService;

    @Test
    void createDriver_hashesPasswordAndDoesNotExposePasswordHash() throws Exception {
        Taxi taxi = saveTaxi("DRIVER-HASH");
        Map<String, Object> request = new HashMap<>();
        request.put("name", "Hash Driver");
        request.put("licenseNumber", "HASH-001");
        request.put("password", "secret-password");
        request.put("taxiId", taxi.getId());

        mockMvc.perform(post("/drivers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Hash Driver"))
                .andExpect(jsonPath("$.licenseNumber").value("HASH-001"))
                .andExpect(jsonPath("$.taxiId").value(taxi.getId()))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        Driver savedDriver = driverRepository.findByName("Hash Driver").orElseThrow();
        assertNotEquals("secret-password", savedDriver.getPasswordHash());
        assertTrue(passwordEncoder.matches("secret-password", savedDriver.getPasswordHash()));
    }

    @Test
    void login_withValidDriverCredentials_returnsJwt() throws Exception {
        Driver driver = saveTaxiWithDriver("AUTH", "Login Driver", "login-password").getDriver();
        Map<String, Object> request = new HashMap<>();
        request.put("name", driver.getName());
        request.put("password", "login-password");

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString())
                .andExpect(jsonPath("$.driver.name").value(driver.getName()));
    }

    @Test
    void updateRide_requiresAuthenticatedDriver() throws Exception {
        Taxi taxi = saveTaxiWithDriver("PATCH", "Patch Driver", "patch-password");
        Ride ride = saveRide(taxi, RideStatus.IN_PROGRESS, "Haarlem", "Amsterdam");

        Map<String, Object> request = new HashMap<>();
        request.put("status", "COMPLETED");
        request.put("dropoffDateTime", LocalDateTime.now().plusMinutes(15).toString());

        mockMvc.perform(patch("/rides/{id}", ride.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());

        String token = jwtService.generateToken(taxi.getDriver());
        mockMvc.perform(patch("/rides/{id}", ride.getId())
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void getRides_filtersByStatusAndTaxiId() throws Exception {
        Taxi matchingTaxi = saveTaxiWithDriver("FILTER-A", "Filter Driver A", "password");
        Taxi otherTaxi = saveTaxiWithDriver("FILTER-B", "Filter Driver B", "password");
        saveRide(matchingTaxi, RideStatus.COMPLETED, "A", "B");
        saveRide(matchingTaxi, RideStatus.CANCELED, "C", "D");
        saveRide(otherTaxi, RideStatus.COMPLETED, "E", "F");

        mockMvc.perform(get("/rides")
                        .queryParam("status", "COMPLETED")
                        .queryParam("taxiId", String.valueOf(matchingTaxi.getId())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("COMPLETED"))
                .andExpect(jsonPath("$[0].taxi.id").value(matchingTaxi.getId()));
    }

    @Test
    void getTaxis_includesAssignedDriverAndRides() throws Exception {
        Taxi taxi = saveTaxiWithDriver("TAXI-LIST", "List Driver", "password");
        saveRide(taxi, RideStatus.COMPLETED, "Station", "Airport");

        mockMvc.perform(get("/taxis"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(taxi.getId()))
                .andExpect(jsonPath("$[0].driver.name").value("List Driver"))
                .andExpect(jsonPath("$[0].rides.length()").value(1));
    }

    private Taxi saveTaxiWithDriver(String licensePlate, String driverName, String password) {
        Taxi taxi = saveTaxi(licensePlate);

        Driver driver = new Driver();
        driver.setName(driverName);
        driver.setLicenseNumber("LIC-" + licensePlate);
        driver.setPasswordHash(passwordEncoder.encode(password));
        driver.setTaxi(taxi);
        driverRepository.save(driver);
        taxi.setDriver(driver);

        return taxi;
    }

    private Ride saveRide(Taxi taxi, RideStatus status, String pickupLocation, String dropoffLocation) {
        Ride ride = new Ride();
        ride.setPickupLocation(pickupLocation);
        ride.setDropoffLocation(dropoffLocation);
        ride.setPickupDateTime(LocalDateTime.now().plusHours(1));
        ride.setStatus(status);
        ride.setTaxi(taxi);
        Ride savedRide = rideRepository.save(ride);
        taxi.getRides().add(savedRide);
        return savedRide;
    }

    private Taxi saveTaxi(String licensePlatePrefix) {
        Taxi taxi = new Taxi();
        taxi.setLicensePlate(licensePlatePrefix + "-" + System.nanoTime());
        taxi.setModel("Toyota Prius");
        taxi.setPassengerCapacity(4);
        return taxiRepository.save(taxi);
    }
}
