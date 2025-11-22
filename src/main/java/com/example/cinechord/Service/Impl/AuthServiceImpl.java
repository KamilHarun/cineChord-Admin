package com.example.cinechord.Service.Impl;

import com.example.cinechord.Dto.AuthResponseDto;
import com.example.cinechord.Dto.LoginRequestDto;
import com.example.cinechord.Entity.AppUser;
import com.example.cinechord.Exception.ErrorMessage;
import com.example.cinechord.Exception.UserNotFoundException;
import com.example.cinechord.Repository.UserRepository;
import com.example.cinechord.Service.AuthService;
import com.example.cinechord.Service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static com.example.cinechord.Exception.ErrorMessage.USER_NOT_FOUND_EXCEPTION;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

// AuthServiceImpl.java daxilində

    @Override
    public AuthResponseDto login(LoginRequestDto request) {

        // 1. Şifrəni yoxla
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        UserDetails userDetails = (UserDetails) userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UserNotFoundException(USER_NOT_FOUND_EXCEPTION));

        // 3. Token yaradırıq (Artıq təmiz görünür)
        String token = jwtService.generateToken(userDetails);

        // 4. Cavab qaytarırıq (UserDetails daxilindəki məlumatları istifadə edirik)
        AuthResponseDto response = new AuthResponseDto();
        response.setToken(token);
        response.setUsername(userDetails.getUsername());
        // Role üçün Authorities-dən çəkirik
        response.setRole(userDetails.getAuthorities().stream().findFirst().get().getAuthority());

        return response;
    }
}