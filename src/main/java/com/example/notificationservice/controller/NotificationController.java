package com.example.notificationservice.controller;
import com.example.notificationservice.dto.NotificationRequestDto;
import com.example.notificationservice.dto.ResponseDto;
import com.example.notificationservice.entity.Channels;
import com.example.notificationservice.service.NotificationService;
import com.example.notificationservice.service.NotificationServiceImpl;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
@Slf4j
@RestController
@RequestMapping("/notify")
public class NotificationController {
    @Autowired
    private NotificationService notificationService;
    @PostMapping("/send")
    public ResponseEntity<ResponseDto> sendNotification(@Valid @RequestBody NotificationRequestDto dto) {
        log.info("Request to send notification for event {} via channels: {}", dto.getEventId(), dto.getChannels());
        ResponseDto response = notificationService.sendNotificationAndReturnResponse(dto);
        return ResponseEntity.ok(response);
    }
    @PostMapping("/sms")
    public ResponseEntity<ResponseDto> sendSms(@Valid @RequestBody NotificationRequestDto dto) {
        dto.setChannels(List.of(Channels.SMS));
        ResponseDto response = notificationService.sendNotificationAndReturnResponse(dto);
        return ResponseEntity.ok(response);
    }
    @PostMapping("/email")
    public ResponseEntity<ResponseDto> sendEmail(@Valid @RequestBody NotificationRequestDto dto) {
        dto.setChannels(List.of(Channels.EMAIL));
        ResponseDto response = notificationService.sendNotificationAndReturnResponse(dto);
        return ResponseEntity.ok(response);
    }
}

