package com.example.cinechord.Repository;

import com.example.cinechord.Entity.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServiceRepository extends JpaRepository<Service, Long> {
    Page<Service> findAllByIsActiveTrueOrderBySortOrderAsc(Pageable pageable);


}
