package com.example.cinechord.Service.Impl;

import com.example.cinechord.Entity.AppUser;
import com.example.cinechord.Repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepo;
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.info("Username is : {}" , username);
        AppUser usersDb = userRepo.findByUsername(username).orElseThrow(()->
                new RuntimeException("User not found"));
        return org.springframework.security.core.userdetails.User.builder()
                .username(usersDb.getUsername())
                .password(usersDb.getPassword())
                .authorities(usersDb.getAuthorities().stream()
                        .map(authority -> new SimpleGrantedAuthority(authority.getUserAuthority().name()))
                        .collect(Collectors.toList()))

                .build();
    }

}