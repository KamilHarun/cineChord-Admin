package com.example.cinechord.Service;

import com.example.cinechord.Dto.AboutRequestDto;
import com.example.cinechord.Dto.AboutResponseDto;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public interface AboutService {

    AboutResponseDto getAboutInfos();


    AboutResponseDto updateAboutPage(AboutRequestDto request, MultipartFile videoFile);
}
