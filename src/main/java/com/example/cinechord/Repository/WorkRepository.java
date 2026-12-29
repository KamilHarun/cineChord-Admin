package com.example.cinechord.Repository;

import com.example.cinechord.Entity.Work;
import com.example.cinechord.Enum.VideoStatus;
import com.example.cinechord.Enum.WorkType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;

@Repository
public interface WorkRepository extends JpaRepository<Work, Long> {

    Page<Work> findByActiveTrueAndShowInGalleryTrue(Pageable pageable);

    // Works səhifəsi: seçilmiş kateqoriya qrupuna görə, serverdə filtr + səhifələmə
    Page<Work> findByActiveTrueAndShowInGalleryTrueAndCategoryIn(
            Collection<WorkType> categories, Pageable pageable);

    Page<Work> findByActiveTrueAndFeaturedTrue(Pageable pageable);

    Page<Work> findAllByActiveTrue(Pageable pageable);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Work w SET w.sortOrder = w.sortOrder + 1 WHERE w.active = true AND w.sortOrder >= :targetOrder")
    void shiftSortOrderDown(@Param("targetOrder") int targetOrder);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Work w SET w.sortOrder = w.sortOrder - 1 WHERE w.active = true AND w.sortOrder > :oldOrder AND w.sortOrder <= :newOrder")
    void shiftUpBetween(@Param("oldOrder") int oldOrder, @Param("newOrder") int newOrder);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Work w SET w.sortOrder = w.sortOrder + 1 WHERE w.active = true AND w.sortOrder >= :newOrder AND w.sortOrder < :oldOrder")
    void shiftDownBetween(@Param("newOrder") int newOrder, @Param("oldOrder") int oldOrder);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Work w SET w.sortOrder = w.sortOrder - 1 WHERE w.active = true AND w.sortOrder > :deletedOrder")
    void shiftSortOrderUpAfterDelete(@Param("deletedOrder") int deletedOrder);

    List<Work> findByActiveTrue(Sort by);

    @Modifying
    @Transactional
    @Query("update Work w set w.videoStatus = :status, w.videoRenditions = :renditions where w.id = :id")
    int updateVideoStatus(@Param("id") Long id,
                          @Param("status") VideoStatus status,
                          @Param("renditions") String renditions);

    List<Work> findByVideoStatusIn(Collection<VideoStatus> statuses);
}