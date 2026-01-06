package com.example.cinechord.Repository;

import com.example.cinechord.Entity.About;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AboutRepository extends JpaRepository<About, Long> {

    Optional<About> findFirstByOrderByIdAsc();
}
