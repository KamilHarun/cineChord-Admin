package com.example.cinechord.Dto.message;

public record VideoProcessMessage(Long workId, String videoKey) {

    public static VideoProcessMessage forWork(Long workId) {
        return new VideoProcessMessage(workId, null);
    }

    public static VideoProcessMessage forKey(String videoKey) {
        return new VideoProcessMessage(null, videoKey);
    }
}

