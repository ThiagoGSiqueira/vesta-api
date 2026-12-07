package com.vesta.vesta_api.domain.event.mapper;

import com.vesta.vesta_api.domain.event.dto.EventCreateDTO;
import com.vesta.vesta_api.domain.event.dto.EventResponseDTO;
import com.vesta.vesta_api.domain.event.model.Event;
import com.vesta.vesta_api.domain.user.model.User;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {
    public Event toEntity(EventCreateDTO request, User user) {
        return Event.create(request.clientName(), user, request.contact(), request.scheduledDate());
    }

    public EventResponseDTO toResponseDto(Event request) {
        return new EventResponseDTO(
                request.getId(),
                request.getClientName(),
                request.getTotalPrice(),
                request.getContact(),
                request.getContactLink(),
                request.getScheduledDate(),
                request.getStatus()
        );
    }
}
