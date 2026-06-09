package com.examplanner.service;

import com.examplanner.config.AppUserDetails;
import com.examplanner.config.JwtService;
import com.examplanner.dto.LoginRequest;
import com.examplanner.dto.LoginResponse;
import com.examplanner.entity.User;
import com.examplanner.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        User user = userRepository.findByUsername(request.username()).orElseThrow();
        AppUserDetails details = new AppUserDetails(user);
        return new LoginResponse(jwtService.generateToken(details), DtoMapper.toUserResponse(user));
    }
}
