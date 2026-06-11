package nl.inholland.exam.odunayo_ajakaye.mapper;

import nl.inholland.exam.odunayo_ajakaye.dto.DriverResponseDto;
import nl.inholland.exam.odunayo_ajakaye.dto.DriverSummaryDto;
import nl.inholland.exam.odunayo_ajakaye.entity.Driver;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DriverMapper {
    @Mapping(target = "taxiId", source = "taxi.id")
    DriverResponseDto toResponseDto(Driver driver);

    DriverSummaryDto toSummaryDto(Driver driver);
}
