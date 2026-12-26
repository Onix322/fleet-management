package com.onix322.app.integration.vehicle;

import com.onix322.app.draft.resource.model.dao.DraftImage;
import com.onix322.app.draft.resource.model.dao.DraftVan;
import com.onix322.app.draft.resource.reposiotry.DraftRepository;
import com.onix322.app.draft.util.DraftStatus;
import com.onix322.app.file.resource.FileService;
import com.onix322.app.image.resource.model.impl.dao.ImageProfile;
import com.onix322.app.vehicle.resource.model.impl.dao.Van;
import com.onix322.app.vehicle.resource.model.impl.dto.*;
import com.onix322.app.vehicle.resource.model.impl.mapper.VehicleMapper;
import com.onix322.app.vehicle.resource.repository.VehicleRepository;
import com.onix322.app.vehicle.resource.service.VanService;
import com.onix322.app.vehicle.util.OperationalStatus;
import com.onix322.app.vehicle.util.OwnershipType;
import com.onix322.http.exception.client.BadRequestException;
import com.onix322.http.exception.client.ConflictException;
import com.onix322.http.exception.client.NotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class VanServiceTest {

    @Mock
    private VehicleRepository<Van> vanRepository;
    @Mock
    private VehicleMapper vanMapper;
    @Mock
    private DraftRepository<DraftVan> draftRepository;
    @Mock
    private FileService fileService;

    private VanService vanService;

    @BeforeEach
    public void setUp() {
        vanService = new VanService(vanRepository, vanMapper, draftRepository, fileService);
    }

    @Test
    public void testCreateFromDraftSuccess() {
        // GIVEN
        DraftVan draft = validDraft();
        DraftImage image = draft.getImages().getFirst();
        Path source = Path.of(image.getPath());
        Path target = Path.of("build/tmp/vehicle").resolve(image.getId() + ".jpeg");

        Van mappedVan = new Van();
        Van savedVan = new Van();
        VanPageDto expected = new VanPageDto();
        expected.setId(savedVan.getId());

        when(draftRepository.find(draft.getId())).thenReturn(Optional.of(draft));
        when(fileService.storagePath("vehicle", draft.getId(), image.getId() + ".jpeg")).thenReturn(target);
        when(vanMapper.toVanFromDraft(draft)).thenReturn(mappedVan);
        when(vanRepository.save(mappedVan)).thenReturn(savedVan);
        when(vanMapper.toVanPageDto(savedVan)).thenReturn(expected);

        // WHEN
        VanPageDto result = vanService.createFromDraft(draft.getId());

        // THEN
        assertEquals(expected, result);
        verify(draftRepository).find(draft.getId());
        verify(fileService).move(source.toFile(), target);
        verify(vanMapper).toVanFromDraft(draft);
        verify(vanRepository).save(mappedVan);
        verify(vanMapper).toVanPageDto(savedVan);
    }

    @Test
    public void testCreateFromDraftWithNullIdThrows() {
        assertThrows(BadRequestException.class, () -> vanService.createFromDraft(null));
        verifyNoInteractions(draftRepository, vanRepository, vanMapper, fileService);
    }

    @Test
    public void testCreateFromDraftWhenNotFoundThrows() {
        UUID draftId = UUID.randomUUID();
        when(draftRepository.find(draftId)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> vanService.createFromDraft(draftId));
        verifyNoInteractions(vanRepository, vanMapper, fileService);
    }

    @Test
    public void testCreateFromDraftWhenFinalizedThrows() {
        DraftVan draft = validDraft();
        draft.setDraftStatus(DraftStatus.FINALIZED);
        when(draftRepository.find(draft.getId())).thenReturn(Optional.of(draft));

        assertThrows(ConflictException.class, () -> vanService.createFromDraft(draft.getId()));
        verifyNoInteractions(vanRepository, vanMapper, fileService);
    }

    @Test
    public void testCreateFromDraftWhenIncompleteThrows() {
        DraftVan draft = new DraftVan();
        draft.setId(UUID.randomUUID());
        draft.setDraftStatus(DraftStatus.IN_PROGRESS);
        when(draftRepository.find(draft.getId())).thenReturn(Optional.of(draft));

        BadRequestException exception = assertThrows(BadRequestException.class,
                () -> vanService.createFromDraft(draft.getId()));

        assertTrue(exception.getMessage().contains("Draft is incomplete"));
        verifyNoInteractions(vanRepository, vanMapper, fileService);
    }

    private DraftVan validDraft() {
        DraftVan draft = new DraftVan();
        draft.setId(UUID.randomUUID());
        draft.setDraftStatus(DraftStatus.IN_PROGRESS);
        draft.setBrand("Mercedes");
        draft.setOwnType(OwnershipType.OWNED);
        draft.setOperationalStatus(OperationalStatus.ACTIVE);
        draft.setVin("VIN");
        draft.setLicensePlate("PLATE");

        DraftImage image = new DraftImage();
        image.setId(UUID.randomUUID());
        image.setName("image.jpeg");
        image.setPath(Path.of("src/test/resources/fixtures/Maz341_1.jpeg").toAbsolutePath().toUri());
        image.setDraft(draft);
        draft.setImages(List.of(image));
        return draft;
    }

    @Test
    public void testUpdateVanSuccess() {
        // GIVEN
        VanUpdateDto givenVan = VanUpdateDto.builder().id(UUID.randomUUID()).build();
        Optional<Van> foundVan = Optional.of(new Van());
        VehicleMotorizedDto expected = VehicleMotorizedDto.builder().build();

        // WHEN
        when(vanRepository.find(givenVan.getId())).thenReturn(foundVan);
        when(vanRepository.save(foundVan.get())).thenReturn(foundVan.get());
        when(vanMapper.toVehicleMotorizedDto(foundVan.get())).thenReturn(expected);

        // THEN
        VehicleMotorizedDto result = vanService.update(givenVan.getId(), givenVan);
        assertEquals(expected, result);
        verify(vanRepository).find(givenVan.getId());
        verify(vanMapper).updateVan(givenVan, foundVan.get());
        verify(vanRepository).save(foundVan.get());
        verify(vanMapper).toVehicleMotorizedDto(foundVan.get());
    }

    @Test
    public void testUpdateWhenThrowsException() {
        assertThrows(BadRequestException.class, () -> vanService.update((UUID) null, (VanUpdateDto) null));
        verify(vanMapper, never()).updateVan(null, (Van) null);
        verify(vanRepository, never()).save((Van) null);
        verify(vanMapper, never()).toVehicleMotorizedDto((Van) null);
    }

    @Test
    public void testGetAllVansSuccess() {
        // GIVEN
        Van givenVan = new Van();
        List<Van> givenListVan = List.of(givenVan);

        VanGetAllDto expectedVanGetAllDto = new VanGetAllDto();
        List<VanGetAllDto> expectedList = List.of(expectedVanGetAllDto);

        when(vanRepository.findAll()).thenReturn(givenListVan);
        when(vanMapper.toVanSummaryDto(givenVan)).thenReturn(expectedVanGetAllDto);

        // WHEN
        List<VanGetAllDto> result = vanService.getAllVans();
        assertEquals(expectedList, result);
        verify(vanRepository).findAll();
        verify(vanMapper, atLeastOnce()).toVanSummaryDto(givenVan);
    }

    @Test
    public void testGetVanPageByVinSuccess() {
        // GIVEN
        Van van = new Van();
        VanPageDto expected = new VanPageDto();

        when(vanRepository.findByVin("VIN123")).thenReturn(Optional.of(van));
        when(vanMapper.toVanPageDto(van)).thenReturn(expected);

        // WHEN
        VanPageDto result = vanService.getVanPageByVin("VIN123");

        // THEN
        assertEquals(expected, result);
        verify(vanRepository).findByVin("VIN123");
        verify(vanMapper).toVanPageDto(van);
    }

    @Test
    public void testGetVanPageByVinWithBlankThrows() {
        assertThrows(BadRequestException.class, () -> vanService.getVanPageByVin(" "));
        verifyNoInteractions(vanRepository, vanMapper);
    }

    @Test
    public void testGetVanPageByVinNotFoundThrows() {
        when(vanRepository.findByVin("MISSING")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> vanService.getVanPageByVin("MISSING"));
        verifyNoInteractions(vanMapper);
    }
}
