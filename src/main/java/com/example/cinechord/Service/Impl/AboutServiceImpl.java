package com.example.cinechord.Service.Impl;

import com.example.cinechord.Config.AboutMapper;
import com.example.cinechord.Dto.AboutRequestDto;
import com.example.cinechord.Dto.AboutResponseDto;
import com.example.cinechord.Entity.About;
import com.example.cinechord.Repository.AboutRepository;
import com.example.cinechord.Repository.ServiceRepository;
import com.example.cinechord.Service.AboutService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AboutServiceImpl implements AboutService {

    private final AboutRepository aboutRepository;
    private final AboutMapper aboutMapper;

    @Override
    public AboutResponseDto getAboutInfos() {
        About about = aboutRepository.findById(1L).orElseGet(() -> {
            About newAbout = new About();
            newAbout.setId(1L);
            newAbout.setMainTitle("OUR STORY");
            return newAbout;
        });
        return aboutMapper.toAboutResponseDto(about);

    }

    @Override
    public AboutResponseDto updateAboutPage(AboutRequestDto request) {
        About about = aboutRepository.findById(1L).orElseGet(() -> {
            About newAbout = new About();
            newAbout.setId(1L);
            return newAbout;
        });

        // DTO-dakı məlumatları Entity-ə yaz
        aboutMapper.updateEntityFromDto(request, about);

        return aboutMapper.toAboutResponseDto(aboutRepository.save(about));
    }
}


