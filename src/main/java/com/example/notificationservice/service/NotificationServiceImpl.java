package com.example.notificationservice.service;
import com.example.notificationservice.dto.NotificationRequestDto;
import com.example.notificationservice.dto.ResponseDto;
import com.example.notificationservice.entity.NotificationEntity;
import com.example.notificationservice.entity.NotificationStatus;
import com.example.notificationservice.exception.NotificationException;
import com.example.notificationservice.entity.Channels;
import com.example.notificationservice.util.EmailUtility;
import com.example.notificationservice.util.TwilioUtility;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import java.util.Optional;
@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final TwilioUtility twilioUtility;
    private final EmailUtility emailUtility;
    private final ModelMapper modelMapper;
    @Override
    public void sendSms(String toPhoneNumber, String message) {
        String validNumber = Optional.ofNullable(toPhoneNumber)
                .filter(s -> !s.isBlank())
                .orElseThrow(() -> new NotificationException("Phone number is missing for SMS channel"));
        twilioUtility.sendSms(validNumber, message);
        log.info(" SMS sent to {}", validNumber);
    }
    @Override
    public void sendEmail(String toEmail, String subject, String body) {
        String validEmail = Optional.ofNullable(toEmail)
                .filter(s -> !s.isBlank())
                .orElseThrow(() -> new NotificationException("Email is missing for Email channel"));
        emailUtility.sendSimpleMail(validEmail, subject, body);
        log.info(" Email sent to {}", validEmail);
    }
    @Override
    @Retry(name = "notificationRetry")
    public void sendNotification(NotificationRequestDto dto) {
        if (dto.getChannels() == null || dto.getChannels().isEmpty()) {
            throw new NotificationException("No notification channels provided");
        }
        dto.getChannels().forEach(channel -> {
            try {
                switch (channel) {
                    case SMS -> sendSms(dto.getMetadata().get("phoneNumber"), dto.getMessage());
                    case EMAIL -> sendEmail(dto.getMetadata().get("email"), dto.getSubject(), dto.getMessage());
                    default -> log.warn(" Unsupported notification channel: {}", channel);
                }
            } catch (NotificationException ne) {
                log.error(" Notification failed on {}: {}", channel, ne.getMessage());
                throw ne;
            } catch (Exception e) {
                log.error(" Unexpected error on {}: {}", channel, e.getMessage(), e);
                throw new NotificationException("Failed to send notification via " + channel, e);
            }
        });
    }
    @Override
    public ResponseDto sendNotificationAndReturnResponse(NotificationRequestDto dto) {
        NotificationEntity entity = modelMapper.map(dto, NotificationEntity.class);
        entity.setStatus(Optional.ofNullable(entity.getStatus())
                .orElse(NotificationStatus.PARTIAL));
        sendNotification(dto);
        return ResponseDto.builder()
                .userId(entity.getUserId())
                .eventId(entity.getEventId())
                .channels(entity.getChannels())
                .status(NotificationStatus.SUCCESS)
                .message("Notification sent successfully via channels: " + entity.getChannels())
                .metadata(entity.getMetadata())
                .build();
    }
}
