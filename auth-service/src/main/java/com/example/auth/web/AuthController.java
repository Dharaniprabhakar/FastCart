package com.example.auth.web;


import com.example.auth.entity.User;
import com.example.auth.service.AuthService;
import com.example.auth.service.JwtService;
import com.example.auth.dto.LoginRequest;
import com.example.auth.dto.SignupRequest;
import com.example.auth.dto.TokenResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "User signup and login endpoints")
public class AuthController {


private final AuthService authService;
private final JwtService jwtService;


@PostMapping("/signup")
@Operation(summary = "Register a new user")
public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
User user = authService.signup(request.getUsername(), request.getPassword(), request.getRole());
return ResponseEntity.ok(user);
}


@PostMapping("/login")
@Operation(summary = "Authenticate and get JWT token")
public ResponseEntity<TokenResponse> login(@RequestBody LoginRequest request) {
User user = authService.validateUser(request.getUsername(), request.getPassword());
String token = jwtService.generateToken(user.getUsername(), user.getRole());
return ResponseEntity.ok(new TokenResponse(token));
}
}