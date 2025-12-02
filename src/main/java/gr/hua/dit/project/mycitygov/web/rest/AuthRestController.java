package gr.hua.dit.project.mycitygov.web.rest;

import gr.hua.dit.project.mycitygov.core.security.JwtUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST Controller for Authentication (Stateless - JWT based).
 * Handles login and returns JWT tokens directly, avoiding external DTOs.
 */
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Endpoints for user login and JWT generation")
public class AuthRestController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    public AuthRestController(AuthenticationManager authenticationManager, JwtUtils jwtUtils) {
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
    }

    /**
     * Authenticates user and returns a JWT token.
     * Request body: {"username": "user@email.com", "password": "yourpassword"}
     * Response: {"token": "eyJhbG...", "type": "Bearer"}
     */
    @Operation(summary = "Authenticate user and receive JWT token")
    @PostMapping("/login")
    public ResponseEntity<String> authenticateUser(@RequestBody Map<String, String> loginDetails) {

        final String username = loginDetails.get("username");
        final String password = loginDetails.get("password");

        // Basic validation
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return ResponseEntity.badRequest().body("{\"error\": \"Missing username or password\"}");
        }

        // 1. Authenticate using Spring Security's AuthenticationManager
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );

        // 2. Set the authentication in the context
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // 3. Generate JWT token
        String jwt = jwtUtils.generateJwtToken(authentication);

        // 4. Return the token directly as a JSON string
        return ResponseEntity.ok("{\"token\": \"" + jwt + "\", \"type\": \"Bearer\"}");
    }
}