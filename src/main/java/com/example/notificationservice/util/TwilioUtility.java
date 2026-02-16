package com.example.notificationservice.util;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Optional;
@Slf4j
@Component
public class TwilioUtility {
    @Value("${twilio.account.sid}")
    private String accountSid;
    @Value("${twilio.auth.token}")
    private String authToken;
    @Value("${twilio.phone.number}")
    private String fromNumber;
    private boolean initialized = false;
    private void init() {
        if (!initialized) {
            Twilio.init(accountSid, authToken);
            initialized = true;
            log.info("Twilio client initialized.");
        }
    }
    public void sendSms(String to, String message) {
        String validatedNumber = Optional.ofNullable(to)
                .filter(s -> s.startsWith("+91") && s.length() >= 10)
                .orElseThrow(() -> new IllegalArgumentException("Invalid or missing phone number: " + to));
        init();
        Message sms = Message.creator(
                        new com.twilio.type.PhoneNumber(validatedNumber),
                        new com.twilio.type.PhoneNumber(fromNumber),
                        Optional.ofNullable(message).orElse("No message content"))
                .create();

        log.info("SMS sent to {} with SID: {}", validatedNumber, sms.getSid());
    }
}

