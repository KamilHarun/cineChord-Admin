package com.example.cinechord.Service;

import com.example.cinechord.Dto.request.HomeSlideRequestDto;
import com.example.cinechord.Dto.request.UploadUrlRequestDto;
import com.example.cinechord.Dto.response.HomeSlideResponseDto;
import com.example.cinechord.Dto.response.PublicHomeSlideDto;
import com.example.cinechord.Dto.response.UploadUrlResponseDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface HomeSlideService {


    UploadUrlResponseDto uploadUrl(@Valid UploadUrlRequestDto request);

    List<HomeSlideResponseDto> getAll();


    HomeSlideResponseDto getById(Long id);

    HomeSlideResponseDto create(@Valid HomeSlideRequestDto requestDto);

    HomeSlideResponseDto updatePublished(Long id, @NotNull(message = "Published status is required") boolean published);

    void reorder(@NotEmpty(message = "Ids must not be empty") List<Long> ids);

    void delete(Long id);

    List<PublicHomeSlideDto> getPublished();

    HomeSlideResponseDto update(Long id, @Valid HomeSlideRequestDto request);
}
