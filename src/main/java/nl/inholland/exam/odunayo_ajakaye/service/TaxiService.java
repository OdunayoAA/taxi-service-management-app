package nl.inholland.exam.odunayo_ajakaye.service;

import nl.inholland.exam.odunayo_ajakaye.dto.TaxiRequestDto;
import nl.inholland.exam.odunayo_ajakaye.entity.Taxi;
import nl.inholland.exam.odunayo_ajakaye.repository.TaxiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaxiService {
    private final TaxiRepository taxiRepository;

    public TaxiService(TaxiRepository taxiRepository) {
        this.taxiRepository = taxiRepository;
    }

    @Transactional(readOnly = true)
    public List<Taxi> findAll() {
        return taxiRepository.findAll();
    }

    public Taxi create(TaxiRequestDto request) {
        Taxi taxi = new Taxi();
        taxi.setLicensePlate(request.licensePlate());
        taxi.setModel(request.model());
        taxi.setPassengerCapacity(request.passengerCapacity());
        return taxiRepository.save(taxi);
    }
}
