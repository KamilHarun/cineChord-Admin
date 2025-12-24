package com.example.cinechord.Service;

import com.example.cinechord.Dto.request.AboutRequestDto;
import com.example.cinechord.Dto.response.AboutResponseDto;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public interface AboutService {

    AboutResponseDto getAboutInfos(String lang);


    AboutResponseDto updateAboutPage(AboutRequestDto request, MultipartFile videoFile);
}
