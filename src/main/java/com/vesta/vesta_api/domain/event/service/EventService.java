package com.vesta.vesta_api.domain.event.service;

import com.vesta.vesta_api.domain.event.dto.EventCreateDTO;
import com.vesta.vesta_api.domain.event.dto.EventResponseDTO;
import com.vesta.vesta_api.domain.event.dto.EventUpdateDTO;
import com.vesta.vesta_api.domain.event.dto.EventUpdateStatusDTO;
import com.vesta.vesta_api.domain.event.mapper.EventMapper;
import com.vesta.vesta_api.domain.event.model.Event;
import com.vesta.vesta_api.domain.event.model.EventStatus;
import com.vesta.vesta_api.domain.event.repository.EventRepository;
import com.vesta.vesta_api.domain.user.model.User;
import com.vesta.vesta_api.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@RequiredArgsConstructor
@Service
public class EventService {

    private final EventRepository eventRepository;
    private final EventMapper eventMapper;

    @Transactional
    public EventResponseDTO create(EventCreateDTO request, User user) {
        Event event = eventMapper.toEntity(request, user);
        eventRepository.save(event);
        return eventMapper.toResponseDto(event);
    }

    @Transactional(readOnly = true)
    public EventResponseDTO getById(Long id, User user) {
        Event event = findByIdAndUser(id, user);
        return eventMapper.toResponseDto(event);
    }

    @Transactional(readOnly = true)
    public List<EventResponseDTO> getAll(boolean active, EventStatus status, User user) {
        List<Event> events;

        if(status != null) {
            events = eventRepository.findAllByUserAndStatus(user, status);
        } else if (active) {
            events = eventRepository.findAllByUserAndStatusNot(user, EventStatus.CANCELED);
        } else {
            events = eventRepository.findAllByUser(user);
        }

        return events.stream().map(eventMapper::toResponseDto).toList();
    }

    @Transactional
    public EventResponseDTO update(Long id, EventUpdateDTO request, User user) {
        Event event = findByIdAndUser(id, user);

        event.renameClient(request.clientName());
        event.changeContact(request.contact());
        event.reschedule(request.scheduledDate());

        return eventMapper.toResponseDto(event);
    }

    @Transactional
    public void delete(Long id, User user) {
        Event event = findByIdAndUser(id, user);
        event.delete();
    }

    @Transactional
    public EventResponseDTO changeStatus(Long id, EventUpdateStatusDTO request, User user) {
        Event event = findByIdAndUser(id, user);
        event.changeStatus(request.status());
        return eventMapper.toResponseDto(event);
    }

    @Transactional
    public void recalculateTotalPrice(Long id, User user, BigDecimal totalPrice) {
        Event event = findByIdAndUser(id, user);
        event.recalculateTotalPrice(totalPrice);
    }

    public Event findByIdAndUser(Long id, User user) {
        return eventRepository.findByIdAndUser(id, user).
                orElseThrow(() -> new ResourceNotFoundException("Evento não encontrado."));
    }
}
