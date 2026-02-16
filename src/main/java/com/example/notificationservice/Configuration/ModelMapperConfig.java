package com.example.notificationservice.configuration;

import com.example.notificationservice.dto.NotificationRequestDto;
import com.example.notificationservice.entity.NotificationEntity;
import org.modelmapper.ModelMapper;
import org.modelmapper.config.Configuration.AccessLevel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
@Configuration
public class ModelMapperConfig {
    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration()
                .setFieldMatchingEnabled(true)
                .setFieldAccessLevel(AccessLevel.PRIVATE)
                .setSkipNullEnabled(true)
                .setAmbiguityIgnored(true);
        mapper.createTypeMap(NotificationRequestDto.class, NotificationEntity.class)
                .addMappings(m -> m.skip(NotificationEntity::setId));
        return mapper;
    }
}
