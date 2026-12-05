package com.vesta.vesta_api.domain.item.service;

import com.vesta.vesta_api.domain.event.model.Event;
import com.vesta.vesta_api.domain.event.service.EventService;
import com.vesta.vesta_api.domain.item.dto.ItemCreateDTO;
import com.vesta.vesta_api.domain.item.dto.ItemResponseDTO;
import com.vesta.vesta_api.domain.item.dto.ItemUpdateDTO;
import com.vesta.vesta_api.domain.item.mapper.ItemMapper;
import com.vesta.vesta_api.domain.item.model.Item;
import com.vesta.vesta_api.domain.item.repository.ItemRepository;
import com.vesta.vesta_api.domain.user.model.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor

@Service
public class ItemService {

    private final ItemRepository itemRepository;
    private final ItemMapper itemMapper;
    private final EventService eventService;

    @Transactional
    public ItemResponseDTO create(ItemCreateDTO request, Long eventId, User user) {
        Event event = eventService.findByIdAndUser(eventId, user);
        Item item = itemMapper.toEntity(request, event);
        itemRepository.save(item);

        return itemMapper.toResponseDto(item);
    }

    @Transactional(readOnly = true)
    public List<ItemResponseDTO> findAllByEventId(Long eventId, User user) {
        Event event = eventService.findByIdAndUser(eventId, user);
        List<Item> items = itemRepository.findByEventId(event.getId());
        return items.stream().map(itemMapper::toResponseDto).toList();
    }

    @Transactional
    public ItemResponseDTO update(ItemUpdateDTO request, Long eventId, Long itemId, User user) {
        Event event = eventService.findByIdAndUser(eventId, user);
        Item item = itemRepository.findByIdAndEventId(itemId, event.getId()).orElseThrow();

        item.renameItem(request.name());
        item.changeUnitPrice(request.unitPrice());
        item.changeQuantity(request.quantity());

        return itemMapper.toResponseDto(item);
    }
}
