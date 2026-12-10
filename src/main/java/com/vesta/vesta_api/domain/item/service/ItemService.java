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
import com.vesta.vesta_api.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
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
        eventService.recalculateTotalPrice(eventId, user, sumAllItemsByEventId(eventId));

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
        Item item = findByIdAndEventId(itemId, event.getId());

        item.renameItem(request.name());
        item.changeUnitPrice(request.unitPrice());
        item.changeQuantity(request.quantity());

        eventService.recalculateTotalPrice(eventId, user, sumAllItemsByEventId(eventId));

        return itemMapper.toResponseDto(item);
    }

    @Transactional
    public void delete(Long eventId, Long itemId, User user) {
        Event event = eventService.findByIdAndUser(eventId, user);
        Item item = findByIdAndEventId(itemId, event.getId());
        itemRepository.delete(item);
        eventService.recalculateTotalPrice(eventId, user, sumAllItemsByEventId(eventId));
    }

    private BigDecimal sumAllItemsByEventId(Long eventId) {
        List<Item> items = itemRepository.findByEventId(eventId);
        BigDecimal total = BigDecimal.ZERO;
        for (Item item : items) {
            if (item.getSubtotal() != null) {
                total = total.add(item.getSubtotal());
            }
        }

        return total;
    }

    public Item findByIdAndEventId(Long itemId, Long eventId) {
        return itemRepository.findByIdAndEventId(itemId, eventId).
                orElseThrow(() -> new ResourceNotFoundException("Item não encontrado."));
    }
}
