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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ItemServiceTest {

    private static final String ITEM_NAME = "itemTest";
    private static final BigDecimal UNIT_PRICE = new BigDecimal("50.00");
    private static final Integer QUANTITY = 2;

    @Captor
    private ArgumentCaptor<Item> itemCaptor;

    @Mock
    private ItemRepository itemRepository;

    @Spy
    private ItemMapper itemMapper;

    @Mock
    private EventService eventService;

    @InjectMocks
    private ItemService itemService;

    @Test
    void shouldCreateItem() {
        Event event = buildEvent();
        ItemCreateDTO request = new ItemCreateDTO(ITEM_NAME, UNIT_PRICE, QUANTITY);
        User user = event.getUser();

        when(eventService.findByIdAndUser(1L, user)).thenReturn(event);
        when(itemRepository.save(any(Item.class))).thenAnswer(invocation -> {
            Item item = invocation.getArgument(0);
            ReflectionTestUtils.setField(item, "id", 1L);
            return item;
        });

        ItemResponseDTO response = itemService.create(request, 1L, user);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals(ITEM_NAME, response.name());
        assertEquals(UNIT_PRICE, response.unitPrice());
        assertEquals(QUANTITY, response.quantity());
        verify(itemRepository).save(itemCaptor.capture());
        Item itemSaved = itemCaptor.getValue();
        assertEquals(event.getId(), itemSaved.getEvent().getId());
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenEventDoesNotExistOnCreate() {
        ItemCreateDTO request = new ItemCreateDTO(ITEM_NAME, UNIT_PRICE, QUANTITY);
        User user = buildUser();

        when(eventService.findByIdAndUser(1L, user)).thenThrow(new ResourceNotFoundException("Evento não encontrado."));

        ResourceNotFoundException e = assertThrows(ResourceNotFoundException.class, () ->
                itemService.create(request, 1L, user)
        );

        assertEquals("Evento não encontrado.", e.getMessage());
        verify(itemRepository, never()).save(any(Item.class));
    }

    @Test
    void shouldReturnAllItemsByEventId() {
        Event event = buildEvent();
        User user = event.getUser();

        Item firstItem = buildItem(event);
        Item secondItem = buildItem(event);
        ReflectionTestUtils.setField(secondItem, "name", "itemTest2");

        when(eventService.findByIdAndUser(1L, user)).thenReturn(event);
        when(itemRepository.findByEventId(1L)).thenReturn(List.of(firstItem, secondItem));

        List<ItemResponseDTO> response = itemService.findAllByEventId(1L, user);

        assertEquals(2, response.size());
        assertEquals(ITEM_NAME, response.get(0).name());
        assertEquals("itemTest2", response.get(1).name());
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenEventDoesNotExistOnFindAll() {
        User user = buildUser();
        when(eventService.findByIdAndUser(1L, user)).thenThrow(new ResourceNotFoundException("Evento não encontrado."));

        ResourceNotFoundException e = assertThrows(ResourceNotFoundException.class, () ->
                itemService.findAllByEventId(1L, user)
        );

        assertEquals("Evento não encontrado.", e.getMessage());
        verifyNoInteractions(itemRepository);
    }

    @Test
    void shouldUpdateItem() {
        Event event = buildEvent();
        User user = event.getUser();
        Item item = buildItem(event);
        ReflectionTestUtils.setField(item, "id", 1L);
        ItemUpdateDTO request = new ItemUpdateDTO("NewItemName", new BigDecimal("75.00"), 5);

        when(eventService.findByIdAndUser(1L, user)).thenReturn(event);
        when(itemRepository.findByIdAndEventId(1L, 1L)).thenReturn(Optional.of(item));

        ItemResponseDTO response = itemService.update(request, 1L, 1L, user);

        assertEquals(1L, response.id());
        assertEquals("NewItemName", response.name());
        assertEquals(new BigDecimal("75.00"), response.unitPrice());
        assertEquals(5, response.quantity());
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenEventDoesNotExistOnUpdate() {
        ItemUpdateDTO request = new ItemUpdateDTO("NewItemName", new BigDecimal("75.00"), 5);
        User user = buildUser();

        when(eventService.findByIdAndUser(1L, user)).thenThrow(new ResourceNotFoundException("Evento não encontrado."));

        ResourceNotFoundException e = assertThrows(ResourceNotFoundException.class, () ->
                itemService.update(request, 1L, 1L, user)
        );

        assertEquals("Evento não encontrado.", e.getMessage());
        verifyNoInteractions(itemRepository);
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenItemDoesNotExistOnUpdate() {
        Event event = buildEvent();
        User user = event.getUser();

        ItemUpdateDTO request = new ItemUpdateDTO("NewItemName", new BigDecimal("75.00"), 5);

        when(eventService.findByIdAndUser(1L, user)).thenReturn(event);
        when(itemRepository.findByIdAndEventId(1L, 1L)).thenReturn(Optional.empty());

        ResourceNotFoundException e = assertThrows(ResourceNotFoundException.class, () ->
                itemService.update(request, 1L, 1L, user)
        );

        assertEquals("Item não encontrado.", e.getMessage());
    }

    @Test
    void shouldDeleteItem() {
        Event event = buildEvent();
        User user = event.getUser();
        Item item = buildItem(event);

        when(eventService.findByIdAndUser(1L, user)).thenReturn(event);
        when(itemRepository.findByIdAndEventId(1L, 1L)).thenReturn(Optional.of(item));

        itemService.delete(1L, 1L, user);

        verify(itemRepository).delete(item);
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenEventDoesNotExistOnDelete() {
        User user = buildUser();

        when(eventService.findByIdAndUser(1L, user)).thenThrow(new ResourceNotFoundException("Evento não encontrado."));

        ResourceNotFoundException e = assertThrows(ResourceNotFoundException.class, () ->
                itemService.delete(1L, 1L, user)
        );

        assertEquals("Evento não encontrado.", e.getMessage());
        verifyNoInteractions(itemRepository);
    }

    @Test
    void shouldThrowResourceNotFoundExceptionWhenItemDoesNotExistOnDelete() {
        Event event = buildEvent();
        User user = event.getUser();
        ReflectionTestUtils.setField(event, "id", 1L);

        when(eventService.findByIdAndUser(1L, user)).thenReturn(event);
        when(itemRepository.findByIdAndEventId(1L, 1L)).thenReturn(Optional.empty());

        ResourceNotFoundException e = assertThrows(ResourceNotFoundException.class, () ->
                itemService.delete(1L, 1L, user)
        );

        assertEquals("Item não encontrado.", e.getMessage());
        verify(itemRepository, never()).delete(any(Item.class));
    }

    private Item buildItem(Event event) {
        return Item.create(event, ITEM_NAME, UNIT_PRICE, QUANTITY);
    }

    private Event buildEvent() {
        User user = buildUser();
        Event event = Event.create("clientTest", user, "12345678900", LocalDate.now().plusDays(30));
        ReflectionTestUtils.setField(event, "id", 1L);
        return event;
    }

    private User buildUser() {
        return User.create("userTest", "test@gmaill.com", "rawPassword", "encryptedPassword");
    }

}