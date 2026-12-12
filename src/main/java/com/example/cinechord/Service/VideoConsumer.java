package com.example.cinechord.Service;

import com.example.cinechord.Config.VideoQueueConfig;
import com.example.cinechord.Dto.message.VideoProcessMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

@Component
@RequiredArgsConstructor
@Slf4j
public class VideoConsumer {


    private final VideoProcessingService videoProcessingService;

    @RabbitListener(queues = VideoQueueConfig.VIDEO_QUEUE)
    public void receive(VideoProcessMessage message) {
        log.info("Video mesajı alındı: workId={}", message.workId());
        videoProcessingService.process(message.workId());
    }
}

