package com.example.cinechord.Service;

import com.example.cinechord.Dto.request.WorkRequestDto;
import com.example.cinechord.Dto.response.WorkResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public interface WorkService {
    Page<WorkResponseDto> getAllActiveWorks(Pageable pageable);

    List<WorkResponseDto> getArchiveWorks();

    Page<WorkResponseDto> getFeatureWorks(Pageable pageable);

    Page<WorkResponseDto> getAllAdminWorks(Pageable pageable);

    WorkResponseDto findById(Long id);




    WorkResponseDto deleteWork(Long id);

    WorkResponseDto updateWork(Long id, WorkRequestDto request, MultipartFile imageFile, MultipartFile previewVideoFile);

    WorkResponseDto createWork(WorkRequestDto request, MultipartFile imageFile, MultipartFile previewVideoFile);

}
