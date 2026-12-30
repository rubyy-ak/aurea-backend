package de.htwberlin.aurea.controller;

import de.htwberlin.aurea.dto.AuthResponse;
import de.htwberlin.aurea.dto.LoginRequest;
import de.htwberlin.aurea.dto.RegisterRequest;
import de.htwberlin.aurea.dto.UserResponse;
import de.htwberlin.aurea.security.AuthUser;
import de.htwberlin.aurea.service.AuthService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
		logger.info("Registering new user");
		return authService.register(request);
	}

	@PostMapping("/login")
	public AuthResponse login(@Valid @RequestBody LoginRequest request) {
		logger.info("Login attempt");
		return authService.login(request);
	}

	@PostMapping("/logout")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String authorization) {
		logger.info("Logging out user");
		authService.logout(authorization.substring("Bearer ".length()).trim());
	}

	@GetMapping("/me")
	public UserResponse me(@AuthenticationPrincipal AuthUser user) {
		logger.info("Getting current user {}", user.id());
		return new UserResponse(user.id(), user.username());
	}
}