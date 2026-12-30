package de.htwberlin.aurea.controller;

import de.htwberlin.aurea.dto.PerfumeRequest;
import de.htwberlin.aurea.dto.PerfumeResponse;
import de.htwberlin.aurea.dto.SuggestionResponse;
import de.htwberlin.aurea.entity.PerfumeStatus;
import de.htwberlin.aurea.entity.ScentFamily;
import de.htwberlin.aurea.security.AuthUser;
import de.htwberlin.aurea.service.PerfumeService;
import de.htwberlin.aurea.service.SuggestionService;
import de.htwberlin.aurea.weather.CurrentWeather;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import de.htwberlin.aurea.dto.ExpenseSummaryResponse;
import java.util.List;

/** REST-Schnittstelle für die Parfüms des angemeldeten Nutzers (Basispfad /api/perfumes). */
@RestController
@RequestMapping("/api/perfumes")
public class PerfumeController {

	private static final Logger logger = LoggerFactory.getLogger(PerfumeController.class);

	private final PerfumeService perfumeService;
	private final SuggestionService suggestionService;

	public PerfumeController(PerfumeService perfumeService, SuggestionService suggestionService) {
		this.perfumeService = perfumeService;
		this.suggestionService = suggestionService;
	}

	/** Liefert alle Parfüms des Nutzers, optional gefiltert und sortiert. */
	@GetMapping
	public List<PerfumeResponse> list(@AuthenticationPrincipal AuthUser user,
	                                  @RequestParam(required = false) PerfumeStatus status,
	                                  @RequestParam(required = false) ScentFamily family,
	                                  @RequestParam(required = false) String q,
	                                  @RequestParam(required = false) Boolean favorite,
	                                  @RequestParam(required = false) String sort) {
		logger.info("Getting perfume list for user {} with status: {}, family: {}, q: {}, favorite: {}, sort: {}",
				user.id(), status, family, q, favorite, sort);
		return perfumeService.list(user.id(), new PerfumeService.Filter(status, family, q, favorite, sort));
	}

	/** Schlägt anhand des Wetters ein Parfüm aus der Sammlung vor. */
	@GetMapping("/suggestion")
	public SuggestionResponse suggestion(@AuthenticationPrincipal AuthUser user,
	                                     @RequestParam(required = false) Double temperature,
	                                     @RequestParam(required = false) Integer weatherCode) {
		logger.info("Getting suggestion with temp{} and weatherCode: {}", temperature, weatherCode);
		return suggestionService.suggest(user.id(), CurrentWeather.ofPlausible(temperature, weatherCode));
	}

	/** Liefert die Ausgabenübersicht der Sammlung. */
	@GetMapping("/summary")
	public ExpenseSummaryResponse summary(@AuthenticationPrincipal AuthUser user) {
		logger.info("Getting expense summary for user {}", user.id());
		return perfumeService.summary(user.id());
	}

	/** Liefert ein einzelnes Parfüm des Nutzers. */
	@GetMapping("/{id}")
	public PerfumeResponse get(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
		logger.info("Getting perfume {} for user {}", id, user.id());
		return perfumeService.get(user.id(), id);
	}

	/** Legt ein neues Parfüm an. */
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PerfumeResponse create(@AuthenticationPrincipal AuthUser user,
	                              @Valid @RequestBody PerfumeRequest request) {
		logger.info("Creating perfume for user {}", user.id());
		return perfumeService.create(user.id(), request);
	}

	/** Ändert ein vorhandenes Parfüm. */
	@PutMapping("/{id}")
	public PerfumeResponse update(@AuthenticationPrincipal AuthUser user, @PathVariable Long id,
	                              @Valid @RequestBody PerfumeRequest request) {
		logger.info("Updating perfume {} for user {}", id, user.id());
		return perfumeService.update(user.id(), id, request);
	}

	/** Löscht ein Parfüm. */
	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void delete(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
		logger.info("Deleting perfume {} for user {}", id, user.id());
		perfumeService.delete(user.id(), id);
	}

	/** Verschiebt ein Parfüm von der Wunschliste in die Sammlung. */
	@PostMapping("/{id}/purchase")
	public PerfumeResponse purchase(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
		logger.info("Purchasing perfume {} for user {}", id, user.id());
		return perfumeService.purchase(user.id(), id);
	}
}