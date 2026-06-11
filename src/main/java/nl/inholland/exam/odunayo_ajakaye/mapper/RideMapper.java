package nl.inholland.exam.odunayo_ajakaye.mapper;

import nl.inholland.exam.odunayo_ajakaye.dto.RideResponseDto;
import nl.inholland.exam.odunayo_ajakaye.dto.TaxiSummaryDto;
import nl.inholland.exam.odunayo_ajakaye.entity.Ride;
import nl.inholland.exam.odunayo_ajakaye.entity.Taxi;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RideMapper {
    RideResponseDto toResponseDto(Ride ride);

    TaxiSummaryDto toTaxiSummaryDto(Taxi taxi);
}
