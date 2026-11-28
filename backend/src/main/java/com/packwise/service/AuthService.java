package com.packwise.service;

import com.packwise.dto.AuthDtos.*;
import com.packwise.dto.UserDto;
import com.packwise.entity.User;
import com.packwise.exception.BusinessException;
import com.packwise.repository.UserRepository;
import com.packwise.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Inscription et connexion. La déconnexion se fait côté client en supprimant le jeton (API sans état). */
@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (!req.password().equals(req.confirmPassword())) {
            throw new BusinessException("Les mots de passe ne correspondent pas");
        }
        if (users.existsByEmailIgnoreCase(req.email())) {
            throw new BusinessException(409, "Cet email est déjà utilisé");
        }
        User user = new User();
        user.setName(req.name().trim());
        user.setEmail(req.email().trim().toLowerCase());
        user.setPasswordHash(encoder.encode(req.password()));
        users.save(user);
        return new AuthResponse(jwt.generateToken(user.getId(), user.getEmail()), UserDto.from(user));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        User user = users.findByEmailIgnoreCase(req.email().trim())
                .filter(u -> encoder.matches(req.password(), u.getPasswordHash()))
                .orElseThrow(() -> new BadCredentialsException("bad credentials"));
        return new AuthResponse(jwt.generateToken(user.getId(), user.getEmail()), UserDto.from(user));
    }
}
