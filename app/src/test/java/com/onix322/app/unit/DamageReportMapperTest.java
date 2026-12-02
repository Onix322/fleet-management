package com.onix322.app.unit;

import com.onix322.app.report.resource.model.impl.dao.ReportDamage;
import com.onix322.app.report.resource.model.impl.dto.DamageReportAddDto;
import com.onix322.app.report.resource.model.impl.mapper.ReportMapper;
import com.onix322.app.vehicle.resource.model.impl.dto.VehicleDto;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class DamageReportMapperTest {

    private final ReportMapper mapper = Mappers.getMapper(ReportMapper.class);

    @Test
    public void testToReportDamage() {
        UUID vehicleId = UUID.randomUUID();
        LocalDateTime created = LocalDateTime.of(2026, 12, 2, 10, 0);

        DamageReportAddDto given = DamageReportAddDto.builder()
                .title("Damage")
                .description("desc")
                .createdAt(created)
                .updatedAt(created)
                .status("OPEN")
                .type("DAMAGE")
                .images(List.of())
                .vehicle(VehicleDto.builder().id(vehicleId).build())
                .build();

        ReportDamage result = mapper.toReportDamage(given);

        assertNotNull(result);
        assertEquals("Damage", result.getTitle());
        assertEquals("desc", result.getDescription());
        assertEquals(created, result.getCreatedAt());
        assertEquals("OPEN", result.getStatus());
        assertEquals("DAMAGE", result.getType());
        assertNotNull(result.getVehicle());
        assertEquals(vehicleId, result.getVehicle().getId());
    }
}
