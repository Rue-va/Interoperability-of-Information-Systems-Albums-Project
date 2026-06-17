package hr.algebra.albums_backend.controller;

import hr.algebra.albums_backend.security.JwtTokenProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    // Login — returns access + refresh tokens
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String role = request.get("role"); // READ_ONLY or FULL_ACCESS

        // Validate inputs
        if (email == null || email.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Email is required"));
        }
        if (role == null ||
                (!role.equals("READ_ONLY") && !role.equals("FULL_ACCESS"))) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Role must be READ_ONLY or FULL_ACCESS"));
        }

        // Generate both tokens
        String accessToken = jwtTokenProvider.generateAccessToken(email, role);
        String refreshToken = jwtTokenProvider.generateRefreshToken(email);

        return ResponseEntity.ok(Map.of(
                "accessToken", accessToken,
                "refreshToken", refreshToken,
                "email", email,
                "role", role,
                "expiresAt", jwtTokenProvider.getExpiration(accessToken).toString()
        ));
    }

    // Refresh — use refresh token to get new access token
    @PostMapping("/refresh")
    public ResponseEntity<?> refresh(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");

        if (!jwtTokenProvider.validateToken(refreshToken)) {
            return ResponseEntity.status(401)
                    .body(Map.of("error", "Invalid or expired refresh token"));
        }

        String email = jwtTokenProvider.getEmail(refreshToken);
        // For refresh we default to READ_ONLY — role comes from new login
        String newAccessToken = jwtTokenProvider
                .generateAccessToken(email, "READ_ONLY");

        return ResponseEntity.ok(Map.of(
                "accessToken", newAccessToken,
                "expiresAt", jwtTokenProvider.getExpiration(newAccessToken).toString()
        ));
    }

    // Config endpoint — tells frontend which API source is active
    @GetMapping("/config")
    public ResponseEntity<?> getConfig(
            @org.springframework.beans.factory.annotation.Value(
                    "${api.source}") String apiSource) {
        return ResponseEntity.ok(Map.of("apiSource", apiSource));
    }
}