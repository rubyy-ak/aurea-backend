package de.htwberlin.aurea.service;

import de.htwberlin.aurea.dto.PerfumeRequest;
import de.htwberlin.aurea.dto.PerfumeResponse;
import de.htwberlin.aurea.dto.PerfumeSuggestionResponse;
import de.htwberlin.aurea.dto.WeatherRequest;
import de.htwberlin.aurea.entity.AppUser;
import de.htwberlin.aurea.entity.Concentration;
import de.htwberlin.aurea.entity.Perfume;
import de.htwberlin.aurea.entity.PerfumeStatus;
import de.htwberlin.aurea.entity.ScentFamily;
import de.htwberlin.aurea.exception.ConflictException;
import de.htwberlin.aurea.exception.NotFoundException;
import de.htwberlin.aurea.repository.AppUserRepository;
import de.htwberlin.aurea.repository.PerfumeRepository;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PerfumeServiceTest {

    private final PerfumeRepository perfumes = mock(PerfumeRepository.class);
    private final AppUserRepository users = mock(AppUserRepository.class);
    private final PerfumeService service = new PerfumeService(perfumes, users);

    private static Perfume perfume(String name, ScentFamily family, PerfumeStatus status) {
        Perfume p = new Perfume(new AppUser("x", "hash"));
        p.setName(name);
        p.setBrand("Brand");
        p.setConcentration(Concentration.EAU_DE_PARFUM);
        p.setFamily(family);
        p.setStatus(status);
        return p;
    }

    private static PerfumeRequest request(String name) {
        return new PerfumeRequest(name, "Brand", Concentration.EAU_DE_PARFUM, ScentFamily.FLORAL,
                null, null, null, 50, new BigDecimal("99.00"), 4, PerfumeStatus.OWNED, false);
    }

    @Test
    void listFiltersByStatus() {
        when(perfumes.findByOwnerIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(
                perfume("Eins", ScentFamily.FRESH, PerfumeStatus.OWNED),
                perfume("Zwei", ScentFamily.WOODY, PerfumeStatus.WISHLIST)));

        List<PerfumeResponse> result = service.list(1L,
                new PerfumeService.Filter(PerfumeStatus.WISHLIST, null, null, null, null));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).name()).isEqualTo("Zwei");
    }

    @Test
    void getReturnsOwnPerfume() {
        when(perfumes.findByIdAndOwnerId(5L, 1L))
                .thenReturn(Optional.of(perfume("Rose", ScentFamily.FLORAL, PerfumeStatus.OWNED)));

        assertThat(service.get(1L, 5L).name()).isEqualTo("Rose");
    }

    @Test
    void getUnknownPerfumeThrowsNotFound() {
        when(perfumes.findByIdAndOwnerId(5L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.get(1L, 5L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void createTrimsNameAndSaves() {
        when(users.getReferenceById(1L)).thenReturn(new AppUser("x", "hash"));
        when(perfumes.save(any(Perfume.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PerfumeResponse result = service.create(1L, request("  Rose  "));

        assertThat(result.name()).isEqualTo("Rose");
        verify(perfumes).save(any(Perfume.class));
    }

    @Test
    void updateChangesFields() {
        when(perfumes.findByIdAndOwnerId(5L, 1L))
                .thenReturn(Optional.of(perfume("Alt", ScentFamily.FRESH, PerfumeStatus.OWNED)));

        PerfumeResponse result = service.update(1L, 5L, request("Neu"));

        assertThat(result.name()).isEqualTo("Neu");
        assertThat(result.family()).isEqualTo(ScentFamily.FLORAL);
    }

    @Test
    void deleteRemovesPerfume() {
        Perfume existing = perfume("Weg", ScentFamily.FRESH, PerfumeStatus.OWNED);
        when(perfumes.findByIdAndOwnerId(5L, 1L)).thenReturn(Optional.of(existing));

        service.delete(1L, 5L);

        verify(perfumes).delete(existing);
    }

    @Test
    void deleteUnknownPerfumeThrowsNotFound() {
        when(perfumes.findByIdAndOwnerId(5L, 1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(1L, 5L)).isInstanceOf(NotFoundException.class);
        verify(perfumes, never()).delete(any(Perfume.class));
    }

    @Test
    void purchaseMovesWishlistPerfumeToOwned() {
        when(perfumes.findByIdAndOwnerId(5L, 1L))
                .thenReturn(Optional.of(perfume("Traum", ScentFamily.GOURMAND, PerfumeStatus.WISHLIST)));

        assertThat(service.purchase(1L, 5L).status()).isEqualTo(PerfumeStatus.OWNED);
    }

    @Test
    void purchaseOfOwnedPerfumeThrowsConflict() {
        when(perfumes.findByIdAndOwnerId(5L, 1L))
                .thenReturn(Optional.of(perfume("Schon da", ScentFamily.FRESH, PerfumeStatus.OWNED)));

        assertThatThrownBy(() -> service.purchase(1L, 5L)).isInstanceOf(ConflictException.class);
    }

    @Test
    void suggestionFindsMatchForWarmWeather() {
        when(perfumes.findByOwnerIdAndStatus(1L, PerfumeStatus.OWNED)).thenReturn(List.of(
                perfume("Holz", ScentFamily.WOODY, PerfumeStatus.OWNED),
                perfume("Frisch", ScentFamily.FRESH, PerfumeStatus.OWNED)));

        PerfumeSuggestionResponse result = service.suggestion(1L, new WeatherRequest(new BigDecimal("25"), null, null));

        assertThat(result.type()).isEqualTo("MATCH_FOUND");
        assertThat(result.perfume().name()).isEqualTo("Frisch");
    }

    @Test
    void suggestionReportsNoMatch() {
        when(perfumes.findByOwnerIdAndStatus(1L, PerfumeStatus.OWNED)).thenReturn(List.of(
                perfume("Holz", ScentFamily.WOODY, PerfumeStatus.OWNED)));

        PerfumeSuggestionResponse result = service.suggestion(1L, new WeatherRequest(new BigDecimal("25"), null, null));

        assertThat(result.type()).isEqualTo("NO_MATCH");
        assertThat(result.perfume()).isNull();
    }
}