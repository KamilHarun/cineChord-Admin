package com.example.cinechord.Mapper;

import com.example.cinechord.Dto.request.AboutRequestDto;
import com.example.cinechord.Dto.response.AboutResponseDto;
import com.example.cinechord.Dto.response.TeamMemberResponseDto;
import com.example.cinechord.Entity.About;
import com.example.cinechord.Entity.TeamMember;
import org.mapstruct.*;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AboutMapper {

    // ===================== ENTITY -> RESPONSE =====================

    /** EN (əsas dil): adlar eynidir, əlavə @Mapping lazım deyil */
    @Mapping(source = "teamMembers", target = "teamMembers", qualifiedByName = "mapTeamMembersEn")
    AboutResponseDto toAboutResponseDto(About about);

    /**
     * AZ: tərcümə sahəsi boşdursa EN mətnə qayıdır (əvvəl saytda boş başlıq/mətn qalırdı).
     * Admin formada sahə boş buraxılanda DB-yə null yox "" yazılır, ona görə firstNonBlank istifadə olunur.
     */
    @Mapping(target = "mainTitle", expression = "java(AboutMapper.firstNonBlank(about.getMainTitleAz(), about.getMainTitle()))")
    @Mapping(target = "subTitle", expression = "java(AboutMapper.firstNonBlank(about.getSubTitleAz(), about.getSubTitle()))")
    @Mapping(target = "whoWeAreText", expression = "java(AboutMapper.firstNonBlank(about.getWhoWeAreTextAz(), about.getWhoWeAreText()))")
    @Mapping(target = "ourMissionText", expression = "java(AboutMapper.firstNonBlank(about.getOurMissionTextAz(), about.getOurMissionText()))")
    @Mapping(target = "ourApproachText", expression = "java(AboutMapper.firstNonBlank(about.getOurApproachTextAz(), about.getOurApproachText()))")
    @Mapping(target = "address", expression = "java(AboutMapper.firstNonBlank(about.getAddressAz(), about.getAddress()))")
    @Mapping(target = "whyTitle", expression = "java(AboutMapper.firstNonBlank(about.getWhyTitleAz(), about.getWhyTitle()))")
    @Mapping(target = "whyDescription", expression = "java(AboutMapper.firstNonBlank(about.getWhyDescriptionAz(), about.getWhyDescription()))")
    @Mapping(source = "teamMembers", target = "teamMembers", qualifiedByName = "mapTeamMembersAz")
    AboutResponseDto toAboutResponseDtoAz(About about);

    /** RU: eyni fallback məntiqi */
    @Mapping(target = "mainTitle", expression = "java(AboutMapper.firstNonBlank(about.getMainTitleRu(), about.getMainTitle()))")
    @Mapping(target = "subTitle", expression = "java(AboutMapper.firstNonBlank(about.getSubTitleRu(), about.getSubTitle()))")
    @Mapping(target = "whoWeAreText", expression = "java(AboutMapper.firstNonBlank(about.getWhoWeAreTextRu(), about.getWhoWeAreText()))")
    @Mapping(target = "ourMissionText", expression = "java(AboutMapper.firstNonBlank(about.getOurMissionTextRu(), about.getOurMissionText()))")
    @Mapping(target = "ourApproachText", expression = "java(AboutMapper.firstNonBlank(about.getOurApproachTextRu(), about.getOurApproachText()))")
    @Mapping(target = "address", expression = "java(AboutMapper.firstNonBlank(about.getAddressRu(), about.getAddress()))")
    @Mapping(target = "whyTitle", expression = "java(AboutMapper.firstNonBlank(about.getWhyTitleRu(), about.getWhyTitle()))")
    @Mapping(target = "whyDescription", expression = "java(AboutMapper.firstNonBlank(about.getWhyDescriptionRu(), about.getWhyDescription()))")
    @Mapping(source = "teamMembers", target = "teamMembers", qualifiedByName = "mapTeamMembersRu")
    AboutResponseDto toAboutResponseDtoRu(About about);

    // ===================== REQUEST -> ENTITY (update) =====================

    /**
     * IGNORE: formada göndərilməyən (null) sahə mövcud dəyəri silmir.
     * Əvvəl hər göndərilməyən sahə (məs. phone, email, whyMediaType) bazada null olurdu.
     * Boş string ("") hələ də sahəni təmizləməyə imkan verir.
     * Fayl/ayrıca CRUD ilə idarə olunanlar ignore edilir.
     */
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "videoUrl", ignore = true)      // fayl yükləmədən gəlir
    @Mapping(target = "whyMediaUrl", ignore = true)   // servis idarə edir
    @Mapping(target = "teamMembers", ignore = true)   // ayrıca CRUD
    void updateEntityFromDto(AboutRequestDto dto, @MappingTarget About about);

    // ===================== TEAM MEMBER =====================

    TeamMemberResponseDto toTeamMemberResponseDto(TeamMember teamMember);

    @Mapping(target = "name", expression = "java(AboutMapper.firstNonBlank(teamMember.getNameAz(), teamMember.getName()))")
    @Mapping(target = "role", expression = "java(AboutMapper.firstNonBlank(teamMember.getRoleAz(), teamMember.getRole()))")
    @Mapping(target = "bio", expression = "java(AboutMapper.firstNonBlank(teamMember.getBioAz(), teamMember.getBio()))")
    TeamMemberResponseDto toTeamMemberResponseDtoAz(TeamMember teamMember);

    @Mapping(target = "name", expression = "java(AboutMapper.firstNonBlank(teamMember.getNameRu(), teamMember.getName()))")
    @Mapping(target = "role", expression = "java(AboutMapper.firstNonBlank(teamMember.getRoleRu(), teamMember.getRole()))")
    @Mapping(target = "bio", expression = "java(AboutMapper.firstNonBlank(teamMember.getBioRu(), teamMember.getBio()))")
    TeamMemberResponseDto toTeamMemberResponseDtoRu(TeamMember teamMember);

    // ===================== LIST MAPPINGS =====================

    @Named("mapTeamMembersEn")
    default List<TeamMemberResponseDto> mapTeamMembersEn(List<TeamMember> teamMembers) {
        if (teamMembers == null) return null;
        return teamMembers.stream().map(this::toTeamMemberResponseDto).collect(Collectors.toList());
    }

    @Named("mapTeamMembersAz")
    default List<TeamMemberResponseDto> mapTeamMembersAz(List<TeamMember> teamMembers) {
        if (teamMembers == null) return null;
        return teamMembers.stream().map(this::toTeamMemberResponseDtoAz).collect(Collectors.toList());
    }

    @Named("mapTeamMembersRu")
    default List<TeamMemberResponseDto> mapTeamMembersRu(List<TeamMember> teamMembers) {
        if (teamMembers == null) return null;
        return teamMembers.stream().map(this::toTeamMemberResponseDtoRu).collect(Collectors.toList());
    }

    // static interface metodu MapStruct üçün mapping metodu sayılmır, yalnız ifadələrdə çağırılır
    static String firstNonBlank(String primary, String fallback) {
        return (primary != null && !primary.isBlank()) ? primary : fallback;
    }
}