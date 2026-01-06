package com.example.cinechord.Service;

import com.example.cinechord.Dto.request.AboutRequestDto;
import com.example.cinechord.Dto.request.TeamMemberRequestDto;
import com.example.cinechord.Dto.response.AboutResponseDto;
import com.example.cinechord.Dto.response.TeamMemberResponseDto;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public interface AboutService {

    AboutResponseDto getAboutInfos(String lang);


    AboutResponseDto updateAboutPage(AboutRequestDto request, MultipartFile videoFile);

    AboutResponseDto updateWhyMedia(MultipartFile whyMediaFile, String whyMediaType);

    void deleteWhyMedia();


    List<TeamMemberResponseDto> getAllTeamMembers(String lang);

    TeamMemberResponseDto addTeamMember(TeamMemberRequestDto teamMemberRequestDto, MultipartFile imageFile);

    TeamMemberResponseDto updateMembers(TeamMemberRequestDto teamMemberRequestDto, MultipartFile imageFile, Long id);

    void deleteTeamMember(Long id);

}
