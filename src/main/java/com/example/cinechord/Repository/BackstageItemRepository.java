package com.example.cinechord.Repository;

import com.example.cinechord.Entity.BackstageItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BackstageItemRepository extends JpaRepository<BackstageItem, Long> {
    List<BackstageItem> findAllByOrderBySortOrderAsc();

    @Query("SELECT b FROM BackstageItem b WHERE b.published = true ORDER BY b.sortOrder ASC ")
    List<BackstageItem> getAllPublishedItems();
}
