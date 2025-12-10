package Intershiptask3.Intershiptask3.utils;

import Intershiptask3.Intershiptask3.AuthService.AuthService;
import Intershiptask3.Intershiptask3.dto.LoginRequest;
import Intershiptask3.Intershiptask3.dto.LoginResponse;
import Intershiptask3.Intershiptask3.dto.RegisterRequest;
import Intershiptask3.Intershiptask3.dto.RegisterResponse;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;

    // Constructor injection
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // ============================================================
    //                   1️⃣ REGISTER USER
    // ============================================================
    @PostMapping("/register")
    public RegisterResponse registerUser(@RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    // ============================================================
    //                   2️⃣ LOGIN USER
    // ============================================================
    @PostMapping("/login")
    public LoginResponse loginUser(@RequestBody LoginRequest request) {
        return authService.login(request);
    }

    // ============================================================
    //                   3️⃣ LOGOUT USER
    // ============================================================
    @PostMapping("/logout")
    public String logoutUser(@RequestParam String username) {
        return authService.logout(username);
    }


    // ============================================================
    //             4️⃣ (OPTIONAL) REFRESH TOKEN
    // ============================================================
    @PostMapping("/refresh")
    public LoginResponse refreshToken(@RequestParam String refreshToken) {
        return authService.refreshToken(refreshToken);  // create this method if needed
    }
}