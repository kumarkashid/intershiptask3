package Intershiptask3.Intershiptask3.AuthService;

import Intershiptask3.Intershiptask3.dto.LoginRequest;
import Intershiptask3.Intershiptask3.dto.LoginResponse;
import Intershiptask3.Intershiptask3.dto.RegisterRequest;
import Intershiptask3.Intershiptask3.dto.RegisterResponse;
import Intershiptask3.Intershiptask3.entity.User;
import Intershiptask3.Intershiptask3.repo.UserRepository;
import Intershiptask3.Intershiptask3.utils.JwtUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository repo;
    private final PasswordEncoder encoder;
    private final JwtUtils jwtUtils;

    public AuthService(UserRepository repo, PasswordEncoder encoder, JwtUtils jwtUtils) {
        this.repo = repo;
        this.encoder = encoder;
        this.jwtUtils = jwtUtils;
    }

    // ============================================================
    //                1 REGISTER LOGIC
    // ============================================================
    public RegisterResponse register(RegisterRequest req) {

        // Check duplicate email
        Optional<User> existingEmail = repo.findByEmail(req.getEmail());
        if (existingEmail.isPresent()) {
            return new RegisterResponse(null, "Email already exists!");
        }

        // Check duplicate username
        Optional<User> existingUser = repo.findByUsername(req.getUsername());
        if (existingUser.isPresent()) {
            return new RegisterResponse(null, "Username already exists!");
        }

        String finalRole = req.getRole();

        if (finalRole == null || finalRole.isEmpty()) {
            finalRole = "USER";   // default fallback
        }

        User user = new User(
                req.getUsername(),
                req.getEmail(),
                encoder.encode(req.getPassword()),
                finalRole,
                null
        );

        repo.save(user);

        return new RegisterResponse(user.getId(), "User registered successfully!");
    }

    // ============================================================
    //                2️  LOGIN LOGIC
    // ============================================================
    public LoginResponse login(LoginRequest req) {

        User user = repo.findByUsername(req.getUsername())
                .orElse(null);

        if (user == null) {
            return new LoginResponse(null, null, null, "User not found!");
        }

        if (!encoder.matches(req.getPassword(), user.getPassword())) {
            return new LoginResponse(null, null, null, "Invalid password!");
        }

        // Generate tokens
        String accessToken = jwtUtils.generateAccessToken(user.getUsername());
        String refreshToken = jwtUtils.generateRefreshToken(user.getUsername());

        // Save refresh token in DB
        user.setRefreshtoken(refreshToken);
        repo.save(user);

        return new LoginResponse(
                user.getId(),
                accessToken,
                refreshToken,
                user.getRole()
        );
    }

    // ============================================================
    //                3️  LOGOUT LOGIC
    // ============================================================
    public String logout(String username) {

        User user = repo.findByUsername(username)
                .orElse(null);

        if (user == null) {
            return "User not found!";
        }

        // Remove stored refresh token to invalidate session
        user.setRefreshtoken(null);
        repo.save(user);

        return "Logout successful!";
    }




    public LoginResponse refreshToken(String refreshToken) {

        // 1️⃣ Validate refresh token
        if (!jwtUtils.isTokenValid(refreshToken)) {
            return new LoginResponse(null, null, null, "Invalid refresh token!");
        }

        // 2️⃣ Extract username
        String username;
        try {
            username = jwtUtils.extractUsername(refreshToken);
        } catch (Exception e) {
            return new LoginResponse(null, null, null, "Could not extract username!");
        }

        // 3️⃣ Get user from DB
        User user = repo.findByUsername(username).orElse(null);
        if (user == null) {
            return new LoginResponse(null, null, null, "User not found!");
        }

        // 4️⃣ Check if refresh token matches the one stored in DB
        if (user.getRefreshtoken() == null || !user.getRefreshtoken().equals(refreshToken)) {
            return new LoginResponse(null, null, null, "Refresh token expired or already used!");
        }

        // 5️⃣ Generate new tokens
        String newAccessToken = jwtUtils.generateAccessToken(username);
        String newRefreshToken = jwtUtils.generateRefreshToken(username);

        // 6️⃣ Save the new refresh token in DB
        user.setRefreshtoken(newRefreshToken);
        repo.save(user);

        // 7️⃣ Return updated login response
        return new LoginResponse(
                user.getId(),
                newAccessToken,
                newRefreshToken,
                user.getRole()
        );
    }
}