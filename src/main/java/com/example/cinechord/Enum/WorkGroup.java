package com.example.cinechord.Enum;

import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;

/**
 * Works səhifəsindəki tablar (ALL / FILMS / COMMERCIAL / CLIPS) və hər tabın daxil etdiyi kateqoriyalar.
 * Qruplaşma yalnız BU faylda dəyişdirilir (frontend heç nə bilmir, yalnız tab adını göndərir).
 */
public enum WorkGroup {

    ALL(EnumSet.allOf(WorkType.class)),
    FILMS(EnumSet.of(WorkType.FILM, WorkType.DOCUMENTARY)),
    COMMERCIAL(EnumSet.of(WorkType.COMMERCIAL, WorkType.SOCIAL)),
    CLIPS(EnumSet.of(WorkType.CLIP, WorkType.MUSIC_VIDEO));

    private final Set<WorkType> types;

    WorkGroup(Set<WorkType> types) {
        this.types = types;
    }

    public Set<WorkType> types() {
        return types;
    }

    /** "films", "FILMS", " Films " -> FILMS. Boş və ya naməlum dəyər -> ALL. */
    public static WorkGroup from(String raw) {
        if (raw == null || raw.isBlank()) return ALL;
        try {
            return valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return ALL;
        }
    }
}