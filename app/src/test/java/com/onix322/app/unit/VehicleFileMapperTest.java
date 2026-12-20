package com.onix322.app.unit;

import com.onix322.app.image.resource.model.impl.dao.ImageProfile;
import com.onix322.app.image.resource.model.impl.dto.ImageProfileDto;
import com.onix322.app.vehicle.resource.model.impl.dao.Van;
import com.onix322.app.vehicle.resource.model.impl.dto.VanAddDto;
import com.onix322.app.vehicle.resource.model.impl.dto.VanGetAllDto;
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

public class VehicleFileMapperTest {

    private final VehicleMapper vehicleMapper = Mappers.getMapper(VehicleMapper.class);

    @Test
    public void testToVan() {
        String brand = "Mercedes";
        String model = "Sprinter";
        Date constructionYear = Date.valueOf("2020-01-01");
        OwnershipType ownType = OwnershipType.OWNED;
        Date registrationDate = Date.valueOf("2020-02-01");
        List<ImageProfileDto> imageDtos = List.of(ImageProfileDto.builder().id(UUID.randomUUID()).build());
        Date lastPTI = Date.valueOf(LocalDate.now());
        String vin = "1234567890";
        OperationalStatus operationalStatus = OperationalStatus.ACTIVE;
        String licensePlate = "ABC123";

        VanAddDto given = VanAddDto.builder()
                .brand(brand)
                .model(model)
                .constructionYear(constructionYear)
                .ownType(ownType)
                .registrationDate(registrationDate)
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

        assertEquals(brand, testResult.getBrand());
        assertEquals(model, testResult.getModel());
        assertEquals(constructionYear, testResult.getConstructionYear());
        assertEquals(ownType, testResult.getOwnType());
        assertEquals(registrationDate, testResult.getRegistrationDate());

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
        existing.setBrand("Mercedes");

        VanUpdateDto given = VanUpdateDto.builder()
                .licensePlate("NEW-PLATE")
                .build();

        vehicleMapper.updateVan(given, existing);

        assertEquals("NEW-PLATE", existing.getLicensePlate());
        assertEquals("OLD-VIN", existing.getVin());
        assertEquals("Mercedes", existing.getBrand());
    }

    @Test
    public void testToVehicleMotorizedDto() {
        ImageProfile image = new ImageProfile();
        image.setId(UUID.randomUUID());

        Van given = new Van();
        given.setVin("VIN");
        given.setLicensePlate("PLATE");
        given.setOperationalStatus(OperationalStatus.WORKSHOP);
        given.setBrand("Mercedes");
        given.setOwnType(OwnershipType.LEASED);
        given.setImages(List.of(image));

        VehicleMotorizedDto result = vehicleMapper.toVehicleMotorizedDto(given);

        assertNotNull(result);
        assertEquals(given.getId(), result.getId());
        assertEquals("VIN", result.getVin());
        assertEquals("PLATE", result.getLicensePlate());
        assertEquals(OperationalStatus.WORKSHOP, result.getOperationalStatus());
        assertEquals("Mercedes", result.getBrand());
        assertEquals(OwnershipType.LEASED, result.getOwnType());
        assertNotNull(result.getImages());
        assertEquals(1, result.getImages().size());
        assertEquals(image.getId(), result.getImages().getFirst().getId());
    }

    @Test
    public void testToVanSummaryDto() {
        ImageProfile first = new ImageProfile();
        first.setId(UUID.randomUUID());
        ImageProfile second = new ImageProfile();
        second.setId(UUID.randomUUID());

        Van given = new Van();
        given.setVin("VIN");
        given.setLicensePlate("PLATE");
        given.setOperationalStatus(OperationalStatus.ACTIVE);
        given.setOwnType(OwnershipType.RENTED);
        given.setTotalMileage(1234L);
        given.setImages(List.of(first, second));

        VanGetAllDto result = vehicleMapper.toVanSummaryDto(given);

        assertNotNull(result);
        assertEquals(given.getId(), result.getId());
        assertEquals("PLATE", result.getLicensePlate());
        assertEquals("VIN", result.getVin());
        assertEquals(OwnershipType.RENTED, result.getOwnershipType());
        assertEquals(1234L, result.getTotalMileage());
        assertEquals(OperationalStatus.ACTIVE, result.getOperationalStatus());
    }

    @Test
    public void testToVanSummaryDtoWithoutOwnershipOrMileage() {
        Van given = new Van();
        given.setLicensePlate("PLATE");

        VanGetAllDto result = vehicleMapper.toVanSummaryDto(given);

        assertNotNull(result);
        assertEquals("PLATE", result.getLicensePlate());
        assertNull(result.getOwnershipType());
        assertNull(result.getTotalMileage());
    }
}
