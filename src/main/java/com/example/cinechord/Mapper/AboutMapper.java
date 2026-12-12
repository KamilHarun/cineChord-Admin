package com.example.cinechord.Mapper;

import com.example.cinechord.Dto.request.AboutRequestDto;
import com.example.cinechord.Dto.response.AboutResponseDto;
import com.example.cinechord.Dto.response.TeamMemberResponseDto;
import com.example.cinechord.Entity.About;
import com.example.cinechord.Entity.TeamMember;
import org.mapstruct.*;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring" , unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AboutMapper {

    /**
     * Entity → Response DTO (English)
     */
    @Mapping(source = "teamMembers", target = "teamMembers", qualifiedByName = "mapTeamMembersEn")
    AboutResponseDto toAboutResponseDto(About about);

    /**
     * Entity → Response DTO (Azerbaijani)
     */
    @Mapping(source = "mainTitleAz", target = "mainTitle")
    @Mapping(source = "subTitleAz", target = "subTitle")
    @Mapping(source = "whoWeAreTextAz", target = "whoWeAreText")
    @Mapping(source = "ourMissionTextAz", target = "ourMissionText")
    @Mapping(source = "ourApproachTextAz", target = "ourApproachText")
    @Mapping(source = "addressAz", target = "address")
    // ✅ WHY CINECHORD FIELD-LƏRİ (ƏLAVƏ EDİLDİ)
    @Mapping(source = "whyTitleAz", target = "whyTitle")
    @Mapping(source = "whyDescriptionAz", target = "whyDescription")
    @Mapping(source = "teamMembers", target = "teamMembers", qualifiedByName = "mapTeamMembersAz")
    AboutResponseDto toAboutResponseDtoAz(About about);

    /**
     * Entity → Response DTO (Russian)
     */
    @Mapping(source = "mainTitleRu", target = "mainTitle")
    @Mapping(source = "subTitleRu", target = "subTitle")
    @Mapping(source = "whoWeAreTextRu", target = "whoWeAreText")
    @Mapping(source = "ourMissionTextRu", target = "ourMissionText")
    @Mapping(source = "ourApproachTextRu", target = "ourApproachText")
    @Mapping(source = "addressRu", target = "address")
    // ✅ WHY CINECHORD FIELD-LƏRİ (RU)
    @Mapping(source = "whyTitleRu", target = "whyTitle")
    @Mapping(source = "whyDescriptionRu", target = "whyDescription")
    @Mapping(source = "teamMembers", target = "teamMembers", qualifiedByName = "mapTeamMembersRu")
    AboutResponseDto toAboutResponseDtoRu(About about);

    /**
     * Request DTO → Entity (Update)
     */
    @Mapping(source = "mainTitle", target = "mainTitle")
    @Mapping(source = "mainTitleAz", target = "mainTitleAz")
    @Mapping(source = "mainTitleRu", target = "mainTitleRu")
    @Mapping(source = "subTitle", target = "subTitle")
    @Mapping(source = "subTitleAz", target = "subTitleAz")
    @Mapping(source = "subTitleRu", target = "subTitleRu")
    @Mapping(source = "whoWeAreText", target = "whoWeAreText")
    @Mapping(source = "whoWeAreTextAz", target = "whoWeAreTextAz")
    @Mapping(source = "whoWeAreTextRu", target = "whoWeAreTextRu")
    @Mapping(source = "ourMissionText", target = "ourMissionText")
    @Mapping(source = "ourMissionTextAz", target = "ourMissionTextAz")
    @Mapping(source = "ourMissionTextRu", target = "ourMissionTextRu")
    @Mapping(source = "ourApproachText", target = "ourApproachText")
    @Mapping(source = "ourApproachTextAz", target = "ourApproachTextAz")
    @Mapping(source = "ourApproachTextRu", target = "ourApproachTextRu")
    // ✅ WHY CINECHORD FIELD-LƏRİ (ƏLAVƏ EDİLDİ)
    @Mapping(source = "whyTitle", target = "whyTitle")
    @Mapping(source = "whyTitleAz", target = "whyTitleAz")
    @Mapping(source = "whyTitleRu", target = "whyTitleRu")
    @Mapping(source = "whyDescription", target = "whyDescription")
    @Mapping(source = "whyDescriptionAz", target = "whyDescriptionAz")
    @Mapping(source = "whyDescriptionRu", target = "whyDescriptionRu")
    @Mapping(source = "address", target = "address")
    @Mapping(source = "addressAz", target = "addressAz")
    @Mapping(source = "addressRu", target = "addressRu")
    @Mapping(source = "phone", target = "phone")
    @Mapping(source = "email", target = "email")
    @Mapping(source = "whyMediaType", target = "whyMediaType")
    @Mapping(target = "videoUrl", ignore = true) // File upload-dan gələcək
    @Mapping(target = "whyMediaUrl", ignore = true) // File upload-dan gələcək
    @Mapping(target = "teamMembers", ignore = true) // Ayrıca CRUD
    void updateEntityFromDto(AboutRequestDto dto, @MappingTarget About about);

    //       TEAM MEMBER ENTITY MAPPINGS

    /**
     * TeamMember Entity → Response DTO (English)
     */
    TeamMemberResponseDto toTeamMemberResponseDto(TeamMember teamMember);

    /**
     * TeamMember Entity → Response DTO (Azerbaijani)
     */
    @Mapping(source = "nameAz", target = "name")
    @Mapping(source = "roleAz", target = "role")
    @Mapping(source = "bioAz", target = "bio")
    TeamMemberResponseDto toTeamMemberResponseDtoAz(TeamMember teamMember);

    /**
     * TeamMember Entity → Response DTO (Russian)
     */
    @Mapping(source = "nameRu", target = "name")
    @Mapping(source = "roleRu", target = "role")
    @Mapping(source = "bioRu", target = "bio")
    TeamMemberResponseDto toTeamMemberResponseDtoRu(TeamMember teamMember);

    //          CUSTOM LIST MAPPINGS

    /**
     * List<TeamMember> → List<TeamMemberResponseDto> (English)
     */
    @Named("mapTeamMembersEn")
    default List<TeamMemberResponseDto> mapTeamMembersEn(List<TeamMember> teamMembers) {
        if (teamMembers == null) return null;
        return teamMembers.stream()
                .map(this::toTeamMemberResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * List<TeamMember> → List<TeamMemberResponseDto> (Azerbaijani)
     */
    @Named("mapTeamMembersAz")
    default List<TeamMemberResponseDto> mapTeamMembersAz(List<TeamMember> teamMembers) {
        if (teamMembers == null) return null;
        return teamMembers.stream()
                .map(this::toTeamMemberResponseDtoAz)
                .collect(Collectors.toList());
    }

    /**
     * List<TeamMember> → List<TeamMemberResponseDto> (Russian)
     */
    @Named("mapTeamMembersRu")
    default List<TeamMemberResponseDto> mapTeamMembersRu(List<TeamMember> teamMembers) {
        if (teamMembers == null) return null;
        return teamMembers.stream()
                .map(this::toTeamMemberResponseDtoRu)
                .collect(Collectors.toList());
    }
}

