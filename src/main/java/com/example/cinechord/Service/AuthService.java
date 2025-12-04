package com.example.cinechord.Service;

import com.example.cinechord.Dto.response.AuthResponseDto;
import com.example.cinechord.Dto.request.LoginRequestDto;
import org.springframework.stereotype.Service;

@Service
public interface AuthService {
    AuthResponseDto login(LoginRequestDto request);

}
