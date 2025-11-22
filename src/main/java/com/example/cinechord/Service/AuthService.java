package com.example.cinechord.Service;

import com.example.cinechord.Dto.AuthResponseDto;
import com.example.cinechord.Dto.LoginRequestDto;
import org.springframework.stereotype.Service;

@Service
public interface AuthService {
    AuthResponseDto login(LoginRequestDto request);

}
