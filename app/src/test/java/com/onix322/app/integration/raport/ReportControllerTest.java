package com.onix322.app.integration.raport;

import com.onix322.app.report.resource.controller.InspectionReportController;
import com.onix322.app.report.resource.model.impl.dao.ReportInspection;
import com.onix322.app.report.resource.model.impl.dto.ReportAddDto;
import com.onix322.app.report.resource.model.impl.dto.ReportSummaryDto;
import com.onix322.app.report.resource.service.InspectionReportService;
import com.onix322.http.exception.client.NotFoundException;
import com.onix322.http.exception.server.InternalServerErrorException;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ReportControllerTest {

    @Mock
    private InspectionReportService reportService;

    private InspectionReportController reportController;

    @BeforeEach
    public void setUpEach() {
        this.reportController = new InspectionReportController(this.reportService);
    }

    @ParameterizedTest
    @MethodSource("createScenarios")
    public void testCreateMethod(Response.Status expectedStatus, Exception thrown) {
        // Given
        ReportAddDto given = new ReportAddDto();
        ReportSummaryDto expected = new ReportSummaryDto();

        if (thrown != null) {
            when(this.reportService.createReport(given)).thenThrow(thrown);
            assertThrows(Exception.class, () -> this.reportController.create(given));
            return;
        }

        // When
        when(this.reportService.createReport(given)).thenReturn(expected);
        Response response = this.reportController.create(given);
        // Then
        assertEquals(expectedStatus.getStatusCode(), response.getStatus());
        assertNotNull(response.getEntity());
        assertEquals(expected, response.getEntity());

    }

    @Test
    public void testGetAllMethod() {
        // When
        Response response = this.reportController.getAll();

        // Then
        assertEquals(200, response.getStatus());
        assertNotNull(response.getEntity());
    }

    @ParameterizedTest
    @MethodSource("getByIdScenarios")
    public void testGetById(Response.Status expectedStatus, Exception thrown) {
        UUID reportId = UUID.randomUUID();

        if (thrown != null) {
            when(this.reportService.getSummaryById(reportId)).thenThrow(thrown);
            assertThrows(thrown.getClass(), () -> this.reportController.getById(reportId));
            return;
        }

        ReportSummaryDto expected = new ReportSummaryDto();
        expected.setId(reportId);

        when(this.reportService.getSummaryById(reportId)).thenReturn(expected);

        Response response = this.reportController.getById(reportId);
        assertEquals(expectedStatus.getStatusCode(), response.getStatus());
        assertNotNull(response.getEntity());
        assertEquals(expected, response.getEntity());
    }

    @ParameterizedTest
    @MethodSource("deleteScenarios")
    public void testDeleteMethod(Response.Status expectedStatus, Boolean expectedSuccess, Throwable thr) {
        // Given
        UUID reportId = UUID.randomUUID();

        if (thr != null) {
            when(this.reportService.delete(reportId)).thenThrow(thr);
            assertThrows(thr.getClass(), () -> this.reportController.delete(reportId));
            return;
        }

        when(this.reportService.delete(reportId)).thenReturn(expectedSuccess);

        // When
        try (Response response = this.reportController.delete(reportId)) {
            // Then
            assertEquals(expectedStatus.getStatusCode(), response.getStatus());
            assertNotNull(response.getEntity());
            assertEquals(true, response.getEntity());
        }
    }

    static Stream<Arguments> deleteScenarios() {
        return Stream.of(
                Arguments.of(Response.Status.OK, Boolean.TRUE, null),
                Arguments.of(Response.Status.INTERNAL_SERVER_ERROR, Boolean.FALSE, new InternalServerErrorException("Unexpected database error"))
        );
    }

    static Stream<Arguments> getByIdScenarios() {
        return Stream.of(
                Arguments.of(Response.Status.OK, (Exception) null),
                Arguments.of(Response.Status.BAD_REQUEST, new BadRequestException("Report id is required")),
                Arguments.of(Response.Status.NOT_FOUND, new NotFoundException("Report not found")),
                Arguments.of(Response.Status.INTERNAL_SERVER_ERROR, new InternalServerErrorException("Unexpected database error"))
        );
    }

    static Stream<Arguments> createScenarios() {
        return Stream.of(
                Arguments.of(Response.Status.CREATED, (Exception) null),
                Arguments.of(Response.Status.BAD_REQUEST, new BadRequestException("Invalid report data")),
                Arguments.of(Response.Status.INTERNAL_SERVER_ERROR, new InternalServerErrorException("Unexpected database error"))
        );
    }
}