package com.example.cinechord.Repository;

import com.example.cinechord.Dto.WorkResponseDto;
import com.example.cinechord.Entity.Work;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface WorkRepository extends JpaRepository<Work,Long> {
    Page<Work> findByIsActiveTrueAndShowInGalleryTrue(Pageable pageable);
    Page<Work> findAllByIsActiveTrue(Pageable pageable); // Soft Delete üçün düzgün metod

    Page<WorkResponseDto> findByIsActiveTrueAndIsFeaturedTrue(Pageable pageable);
}



