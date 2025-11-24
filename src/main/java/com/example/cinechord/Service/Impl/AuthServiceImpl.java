package com.example.cinechord.Service.Impl;

import com.example.cinechord.Dto.AuthResponseDto;
import com.example.cinechord.Dto.LoginRequestDto;
import com.example.cinechord.Entity.AppUser;
import com.example.cinechord.Exception.ErrorMessage;
import com.example.cinechord.Exception.UserNotFoundException;
import com.example.cinechord.Repository.UserRepository;
import com.example.cinechord.Service.AuthService;
import com.example.cinechord.Service.JwtService;
import com.example.cinechord.Service.MailService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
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
    private final MailService mailService;


// AuthServiceImpl.java daxilində

    @Override
    public AuthResponseDto login(LoginRequestDto request) {

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        AppUser user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new UserNotFoundException(USER_NOT_FOUND_EXCEPTION));

        UserDetails userDetails = org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(user.getAuthorities())
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();

        String token = jwtService.generateToken(userDetails);

        AuthResponseDto response = new AuthResponseDto();
        response.setToken(token);
        response.setUsername(user.getUsername());
        // TEHLÜKƏSİZ ROLE
        String role = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .findFirst()
                .orElse("ROLE_USER");
        response.setRole(role);

        return response;
    }
}