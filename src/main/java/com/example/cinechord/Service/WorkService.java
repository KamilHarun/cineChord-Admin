package com.example.cinechord.Service;

import com.example.cinechord.Dto.WorkRequestDto;
import com.example.cinechord.Dto.WorkResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public interface WorkService {
    Page<WorkResponseDto> getAllActiveWorks(Pageable pageable);

    Page<WorkResponseDto> getArchiveWorks(Pageable pageable);

    Page<WorkResponseDto> getFeatureWorks(Pageable pageable);

    Page<WorkResponseDto> getAllAdminWorks(Pageable pageable);

    WorkResponseDto findById(Long id);




    WorkResponseDto deleteWork(Long id);

    WorkResponseDto updateWork(Long id, WorkRequestDto request, MultipartFile imageFile, MultipartFile previewVideoFile);

    WorkResponseDto createWork(WorkRequestDto request, MultipartFile imageFile, MultipartFile previewVideoFile);

}
