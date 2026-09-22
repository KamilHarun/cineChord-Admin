package com.example.cinechord.Repository;

import com.example.cinechord.Entity.Work;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Range;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WorkRepository extends JpaRepository<Work,Long> {
    Page<Work> findByActiveTrueAndShowInGalleryTrue(Pageable pageable);

    Page<Work> findAllByActiveTrue(Pageable pageable);

    Page<Work> findByActiveTrueAndFeaturedTrue(Pageable pageable);

    <T> Optional<T> findAllByArchivedTrue(Sort sortOrder);

}



