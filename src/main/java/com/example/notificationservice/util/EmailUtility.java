package com.example.notificationservice.util;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;
import java.util.Optional;
@Slf4j
@Component
@RequiredArgsConstructor
public class EmailUtility {
@Autowired
private JavaMailSender mailSender;
public void sendSimpleMail(String to, String subject, String body) {
        Optional.ofNullable(to)
                .filter(s -> !s.isBlank())
                .orElseThrow(() -> new IllegalArgumentException("Recipient email is missing or invalid"));
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(to);
        msg.setSubject(Optional.ofNullable(subject).orElse("No Subject"));
        msg.setText(Optional.ofNullable(body).orElse(""));
        mailSender.send(msg);
        log.info("Email sent successfully to {}", to);
}
}


