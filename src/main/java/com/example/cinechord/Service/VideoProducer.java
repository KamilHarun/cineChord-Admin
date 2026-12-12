package com.example.cinechord.Service;

import com.example.cinechord.Config.VideoQueueConfig;
import com.example.cinechord.Dto.message.VideoProcessMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class VideoProducer {

    private final RabbitTemplate rabbitTemplate;

    public void send(Long workId) {
        // default exchange: routing key = queue adı
        rabbitTemplate.convertAndSend(VideoQueueConfig.VIDEO_QUEUE, VideoProcessMessage.forWork(workId));
        log.info("Video emal mesajı göndərildi: workId={}", workId);
    }

    public void sendVideoKey(String videoKey) {
        rabbitTemplate.convertAndSend(VideoQueueConfig.VIDEO_QUEUE, VideoProcessMessage.forKey(videoKey));
    }

}
