package com.example.notificationservice.service;
import com.example.notificationservice.dto.NotificationRequestDto;
import com.example.notificationservice.dto.ResponseDto;
import org.springframework.stereotype.Service;
@Service
public interface NotificationService{
    void sendSms(String toPhoneNumber, String message);
    void sendEmail(String toEmail, String subject, String body);
    void sendNotification(NotificationRequestDto dto);
    ResponseDto sendNotificationAndReturnResponse(NotificationRequestDto dto);
}
