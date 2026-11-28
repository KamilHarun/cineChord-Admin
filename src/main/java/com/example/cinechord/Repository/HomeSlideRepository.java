package com.example.cinechord.Repository;

import com.example.cinechord.Dto.response.HomeSlideResponseDto;
import com.example.cinechord.Entity.HomeSlide;
import io.github.bucket4j.VerboseResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface HomeSlideRepository extends JpaRepository <HomeSlide,Long > {
    List<HomeSlide> findAllByOrderBySortOrderAsc();

    Optional<HomeSlide> findTopByOrderBySortOrderDesc();

    List<HomeSlide> findAllByPublishedTrueOrderBySortOrderAsc();
}
