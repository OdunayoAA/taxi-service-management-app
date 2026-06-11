package nl.inholland.exam.odunayo_ajakaye.service;

import nl.inholland.exam.odunayo_ajakaye.dto.RideRequestDto;
import nl.inholland.exam.odunayo_ajakaye.dto.RideUpdateRequestDto;
import nl.inholland.exam.odunayo_ajakaye.entity.Ride;
import nl.inholland.exam.odunayo_ajakaye.entity.Taxi;
import nl.inholland.exam.odunayo_ajakaye.enums.RideStatus;
import nl.inholland.exam.odunayo_ajakaye.exception.ResourceNotFoundException;
import nl.inholland.exam.odunayo_ajakaye.exception.RideValidationException;
import nl.inholland.exam.odunayo_ajakaye.repository.RideRepository;
import nl.inholland.exam.odunayo_ajakaye.repository.TaxiRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RideService {
    private final RideRepository rideRepository;
    private final TaxiRepository taxiRepository;

    public RideService(RideRepository rideRepository, TaxiRepository taxiRepository) {
        this.rideRepository = rideRepository;
        this.taxiRepository = taxiRepository;
    }

    @Transactional
    public Ride create(RideRequestDto request) {
        Taxi taxi = taxiRepository.findById(request.taxiId())
                .orElseThrow(() -> new RideValidationException("Taxi not found", HttpStatus.NOT_FOUND));

        validateRideCreation(request, taxi);

        Ride ride = new Ride();
        ride.setPickupLocation(request.pickupLocation());
        ride.setDropoffLocation(request.dropoffLocation());
        ride.setPickupDateTime(request.pickupDateTime());
        ride.setStatus(request.status());
        ride.setTaxi(taxi);
        return rideRepository.save(ride);
    }

    @Transactional(readOnly = true)
    public List<Ride> findAll(RideStatus status, Long taxiId) {
        if (status != null && taxiId != null) {
            return rideRepository.findByStatusAndTaxiId(status, taxiId);
        }

        if (status != null) {
            return rideRepository.findByStatus(status);
        }

        if (taxiId != null) {
            return rideRepository.findByTaxiId(taxiId);
        }

        return rideRepository.findAll();
    }

    @Transactional
    public Ride update(long id, RideUpdateRequestDto request) {
        Ride ride = rideRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ride not found"));

        if (request.dropoffLocation() != null) {
            if (request.dropoffLocation().isBlank()) {
                throw new IllegalArgumentException("Dropoff location cannot be blank");
            }
            ride.setDropoffLocation(request.dropoffLocation());
        }

        if (request.dropoffDateTime() != null) {
            ride.setDropoffDateTime(request.dropoffDateTime());
        }

        if (request.status() != null) {
            ride.setStatus(request.status());
        }

        return rideRepository.save(ride);
    }

    private void validateRideCreation(RideRequestDto request, Taxi taxi) {
        if (taxi.getDriver() == null) {
            throw new RideValidationException("Taxi must have a driver assigned");
        }

        if (request.status() != RideStatus.REQUESTED) {
            throw new RideValidationException("Ride status must be REQUESTED on creation");
        }

        if (request.pickupDateTime().isBefore(LocalDateTime.now())) {
            throw new RideValidationException("Pickup date time must not be in the past");
        }

        if (rideRepository.existsByTaxiIdAndStatus(taxi.getId(), RideStatus.REQUESTED)) {
            throw new RideValidationException("Taxi already has a requested ride");
        }
    }
}
