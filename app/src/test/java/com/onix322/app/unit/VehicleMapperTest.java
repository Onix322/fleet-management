package com.onix322.app.unit;

import com.onix322.app.details.resource.model.imp.dao.VehicleDetails;
import com.onix322.app.details.resource.model.imp.dto.VehicleDetailsDto;
import com.onix322.app.image.resource.model.impl.dao.ImageProfile;
import com.onix322.app.image.resource.model.impl.dto.ImageProfileDto;
import com.onix322.app.vehicle.resource.model.impl.dao.Van;
import com.onix322.app.vehicle.resource.model.impl.dto.VanAddDto;
import com.onix322.app.vehicle.resource.model.impl.dto.VanSummaryDto;
import com.onix322.app.vehicle.resource.model.impl.dto.VanUpdateDto;
import com.onix322.app.vehicle.resource.model.impl.dto.VehicleMotorizedDto;
import com.onix322.app.vehicle.resource.model.impl.mapper.VehicleMapper;
import com.onix322.app.vehicle.util.OperationalStatus;
import com.onix322.app.vehicle.util.OwnershipType;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class VehicleMapperTest {

    private final VehicleMapper vehicleMapper = Mappers.getMapper(VehicleMapper.class);

    @Test
    public void testToVan() {
        VehicleDetailsDto detailsDto = VehicleDetailsDto.builder()
                .brand("Mercedes")
                .model("Sprinter")
                .constructionYear(Date.valueOf("2020-01-01"))
                .ownType(OwnershipType.OWNED)
                .registrationDate(Date.valueOf("2020-02-01"))
                .build();
        List<ImageProfileDto> imageDtos = List.of(ImageProfileDto.builder().id(UUID.randomUUID()).build());
        Date lastPTI = Date.valueOf(LocalDate.now());
        String vin = "1234567890";
        OperationalStatus operationalStatus = OperationalStatus.ACTIVE;
        String licensePlate = "ABC123";

        VanAddDto given = VanAddDto.builder()
                .details(detailsDto)
                .images(imageDtos)
                .lastPTI(lastPTI)
                .licensePlate(licensePlate)
                .operationalStatus(operationalStatus)
                .vin(vin)
                .build();

        Van testResult = vehicleMapper.toVan(given);

        assertNotNull(testResult);
        assertEquals(vin, testResult.getVin());
        assertEquals(licensePlate, testResult.getLicensePlate());
        assertEquals(lastPTI, testResult.getLastPTI());
        assertEquals(operationalStatus, testResult.getOperationalStatus());

        assertNotNull(testResult.getDetails());
        assertEquals(detailsDto.getBrand(), testResult.getDetails().getBrand());
        assertEquals(detailsDto.getModel(), testResult.getDetails().getModel());
        assertEquals(detailsDto.getConstructionYear(), testResult.getDetails().getConstructionYear());
        assertEquals(detailsDto.getOwnType(), testResult.getDetails().getOwnType());
        assertEquals(detailsDto.getRegistrationDate(), testResult.getDetails().getRegistrationDate());
        assertSame(testResult, testResult.getDetails().getVehicle());

        assertNotNull(testResult.getImages());
        assertEquals(imageDtos.size(), testResult.getImages().size());
        testResult.getImages().forEach(image -> assertSame(testResult, image.getVehicle()));
    }

    @Test
    public void testToNewVanClearsClientProvidedImageIds() {
        UUID clientImageId = UUID.randomUUID();
        VanAddDto given = VanAddDto.builder()
                .licensePlate("ABC123")
                .images(List.of(ImageProfileDto.builder().id(clientImageId).build()))
                .build();

        Van testResult = vehicleMapper.toNewVan(given);

        assertNotNull(testResult.getImages());
        assertEquals(1, testResult.getImages().size());
        assertNull(testResult.getImages().getFirst().getId());
    }

    @Test
    public void testUpdateVanIgnoresNullFields() {
        Van existing = new Van();
        existing.setVin("OLD-VIN");
        existing.setLicensePlate("OLD-PLATE");
        VehicleDetails details = new VehicleDetails();
        details.setBrand("Mercedes");
        existing.setDetails(details);

        VanUpdateDto given = VanUpdateDto.builder()
                .licensePlate("NEW-PLATE")
                .build();

        vehicleMapper.updateVan(given, existing);

        assertEquals("NEW-PLATE", existing.getLicensePlate());
        assertEquals("OLD-VIN", existing.getVin());
        assertSame(details, existing.getDetails());
        assertSame(existing, existing.getDetails().getVehicle());
    }

    @Test
    public void testToVehicleMotorizedDto() {
        VehicleDetails details = new VehicleDetails();
        details.setBrand("Mercedes");
        details.setOwnType(OwnershipType.LEASED);

        ImageProfile image = new ImageProfile();
        image.setId(UUID.randomUUID());

        Van given = new Van();
        given.setVin("VIN");
        given.setLicensePlate("PLATE");
        given.setOperationalStatus(OperationalStatus.WORKSHOP);
        given.setDetails(details);
        given.setImages(List.of(image));

        VehicleMotorizedDto result = vehicleMapper.toVehicleMotorizedDto(given);

        assertNotNull(result);
        assertEquals(given.getId(), result.getId());
        assertEquals("VIN", result.getVin());
        assertEquals("PLATE", result.getLicensePlate());
        assertEquals(OperationalStatus.WORKSHOP, result.getOperationalStatus());
        assertNotNull(result.getDetails());
        assertEquals("Mercedes", result.getDetails().getBrand());
        assertEquals(OwnershipType.LEASED, result.getDetails().getOwnType());
        assertNotNull(result.getImages());
        assertEquals(1, result.getImages().size());
        assertEquals(image.getId(), result.getImages().getFirst().getId());
    }

    @Test
    public void testToVanSummaryDto() {
        VehicleDetails details = new VehicleDetails();
        details.setOwnType(OwnershipType.RENTED);
        details.setTotalMileage(1234L);

        ImageProfile first = new ImageProfile();
        first.setId(UUID.randomUUID());
        ImageProfile second = new ImageProfile();
        second.setId(UUID.randomUUID());

        Van given = new Van();
        given.setVin("VIN");
        given.setLicensePlate("PLATE");
        given.setOperationalStatus(OperationalStatus.ACTIVE);
        given.setDetails(details);
        given.setImages(List.of(first, second));

        VanSummaryDto result = vehicleMapper.toVanSummaryDto(given);

        assertNotNull(result);
        assertEquals(given.getId(), result.getId());
        assertEquals("PLATE", result.getLicensePlate());
        assertEquals("VIN", result.getVin());
        assertEquals(OwnershipType.RENTED, result.getOwnershipType());
        assertEquals(1234L, result.getTotalMileage());
        assertEquals(OperationalStatus.ACTIVE, result.getOperationalStatus());
        assertNotNull(result.getImageProfileDto());
        assertEquals(first.getId(), result.getImageProfileDto().getId());
    }

    @Test
    public void testToVanSummaryDtoWithoutDetailsOrImages() {
        Van given = new Van();
        given.setLicensePlate("PLATE");

        VanSummaryDto result = vehicleMapper.toVanSummaryDto(given);

        assertNotNull(result);
        assertEquals("PLATE", result.getLicensePlate());
        assertNull(result.getOwnershipType());
        assertNull(result.getTotalMileage());
        assertNull(result.getImageProfileDto());
    }
}
