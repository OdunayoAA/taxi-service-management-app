package nl.inholland.exam.odunayo_ajakaye.mapper;

import nl.inholland.exam.odunayo_ajakaye.dto.TaxiRequestDto;
import nl.inholland.exam.odunayo_ajakaye.dto.TaxiResponseDto;
import nl.inholland.exam.odunayo_ajakaye.dto.TaxiSummaryDto;
import nl.inholland.exam.odunayo_ajakaye.entity.Taxi;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {DriverMapper.class, RideMapper.class})
public interface TaxiMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "driver", ignore = true)
    @Mapping(target = "rides", ignore = true)
    Taxi toEntity(TaxiRequestDto request);

    TaxiResponseDto toResponseDto(Taxi taxi);

    TaxiSummaryDto toSummaryDto(Taxi taxi);
}
