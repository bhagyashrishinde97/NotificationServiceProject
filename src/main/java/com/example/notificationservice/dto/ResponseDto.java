package com.example.notificationservice.dto;
import com.example.notificationservice.entity.Channels;
import com.example.notificationservice.entity.NotificationStatus;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResponseDto {
    private String eventId;               // Unique identifier of the notification event
    private String userId;                // User associated with the notification
    private List<Channels> channels;        // Channels used (EMAIL, SMS)
    private NotificationStatus status;    // SUCCESS, FAILED, PARTIAL
    private String message;               // Human-readable response message
    private Map<String, String> metadata;
}
