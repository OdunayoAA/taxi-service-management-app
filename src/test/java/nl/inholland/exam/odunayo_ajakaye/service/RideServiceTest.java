package nl.inholland.exam.odunayo_ajakaye.service;

import nl.inholland.exam.odunayo_ajakaye.dto.RideRequestDto;
import nl.inholland.exam.odunayo_ajakaye.entity.Driver;
import nl.inholland.exam.odunayo_ajakaye.entity.Ride;
import nl.inholland.exam.odunayo_ajakaye.entity.Taxi;
import nl.inholland.exam.odunayo_ajakaye.enums.RideStatus;
import nl.inholland.exam.odunayo_ajakaye.exception.RideValidationException;
import nl.inholland.exam.odunayo_ajakaye.repository.RideRepository;
import nl.inholland.exam.odunayo_ajakaye.repository.TaxiRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RideServiceTest {
    @Mock
    private RideRepository rideRepository;

    @Mock
    private TaxiRepository taxiRepository;

    @InjectMocks
    private RideService rideService;

    private Taxi taxi;
    private RideRequestDto validRequest;

    @BeforeEach
    void setUp() {
        taxi = new Taxi();
        taxi.setId(1L);
        taxi.setLicensePlate("TX-100");
        taxi.setModel("Toyota Prius");
        taxi.setPassengerCapacity(4);
        taxi.setDriver(new Driver());

        validRequest = new RideRequestDto(
                "Haarlem Station",
                "Inholland Haarlem",
                1L,
                LocalDateTime.now().plusHours(1),
                RideStatus.REQUESTED
        );
    }

    @Test
    void create_whenTaxiDoesNotExist_throwsRideValidationException() {
        when(taxiRepository.findById(1L)).thenReturn(Optional.empty());

        RideValidationException exception =
                assertThrows(RideValidationException.class, () -> rideService.create(validRequest));

        assertEquals("Taxi not found", exception.getMessage());
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        verify(rideRepository, never()).save(any());
    }

    @Test
    void create_whenTaxiHasNoDriver_throwsRideValidationException() {
        taxi.setDriver(null);
        when(taxiRepository.findById(1L)).thenReturn(Optional.of(taxi));

        RideValidationException exception =
                assertThrows(RideValidationException.class, () -> rideService.create(validRequest));

        assertEquals("Taxi must have a driver assigned", exception.getMessage());
        verify(rideRepository, never()).save(any());
    }

    @Test
    void create_whenStatusIsNotRequested_throwsRideValidationException() {
        RideRequestDto request = new RideRequestDto(
                "Haarlem Station",
                "Inholland Haarlem",
                1L,
                LocalDateTime.now().plusHours(1),
                RideStatus.IN_PROGRESS
        );
        when(taxiRepository.findById(1L)).thenReturn(Optional.of(taxi));

        RideValidationException exception =
                assertThrows(RideValidationException.class, () -> rideService.create(request));

        assertEquals("Ride status must be REQUESTED on creation", exception.getMessage());
        verify(rideRepository, never()).save(any());
    }

    @Test
    void create_whenPickupDateTimeIsInPast_throwsRideValidationException() {
        RideRequestDto request = new RideRequestDto(
                "Haarlem Station",
                "Inholland Haarlem",
                1L,
                LocalDateTime.now().minusMinutes(1),
                RideStatus.REQUESTED
        );
        when(taxiRepository.findById(1L)).thenReturn(Optional.of(taxi));

        RideValidationException exception =
                assertThrows(RideValidationException.class, () -> rideService.create(request));

        assertEquals("Pickup date time must not be in the past", exception.getMessage());
        verify(rideRepository, never()).save(any());
    }

    @Test
    void create_whenTaxiAlreadyHasRequestedRide_throwsRideValidationException() {
        when(taxiRepository.findById(1L)).thenReturn(Optional.of(taxi));
        when(rideRepository.existsByTaxiIdAndStatus(1L, RideStatus.REQUESTED)).thenReturn(true);

        RideValidationException exception =
                assertThrows(RideValidationException.class, () -> rideService.create(validRequest));

        assertEquals("Taxi already has a requested ride", exception.getMessage());
        verify(rideRepository, never()).save(any());
    }

    @Test
    void create_whenRulesPass_savesRide() {
        Ride savedRide = new Ride();
        savedRide.setId(10L);
        savedRide.setTaxi(taxi);
        savedRide.setStatus(RideStatus.REQUESTED);

        when(taxiRepository.findById(1L)).thenReturn(Optional.of(taxi));
        when(rideRepository.existsByTaxiIdAndStatus(1L, RideStatus.REQUESTED)).thenReturn(false);
        when(rideRepository.save(any(Ride.class))).thenReturn(savedRide);

        Ride result = rideService.create(validRequest);

        assertEquals(10L, result.getId());
        verify(rideRepository).save(any(Ride.class));
    }
}
