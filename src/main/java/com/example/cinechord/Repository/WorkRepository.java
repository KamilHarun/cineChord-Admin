package com.example.cinechord.Repository;

import com.example.cinechord.Dto.WorkResponseDto;
import com.example.cinechord.Entity.Work;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Range;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkRepository extends JpaRepository<Work,Long> {
    Page<Work> findByIsActiveTrueAndShowInGalleryTrue(Pageable pageable);

    Page<Work> findAllByIsActiveTrue(Pageable pageable);

    Page<Work> findByIsActiveTrueAndIsFeaturedTrueOrderBySortOrderAsc(Pageable pageable);

    Page <WorkResponseDto> findByIsActiveTrueAndIsFeaturedTrue(Pageable pageable);

    Page<Work> findAllByActiveTrue(Pageable pageable);
}
