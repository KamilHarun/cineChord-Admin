package com.example.cinechord.Repository;

import com.example.cinechord.Dto.ContactRequestDto;
import com.example.cinechord.Dto.ContactResponseDto;
import com.example.cinechord.Entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface ContactRepository extends JpaRepository<Contact , Long> {


    List<Contact> findAllByOrderByCreatedAtDesc();


    Collection<Contact> findByIsReadFalseOrderByCreatedAtDesc();


}
