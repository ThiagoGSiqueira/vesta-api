package com.vesta.vesta_api.domain.item.service;

import com.vesta.vesta_api.domain.event.model.Event;
import com.vesta.vesta_api.domain.event.service.EventService;
import com.vesta.vesta_api.domain.item.dto.ItemCreateDTO;
import com.vesta.vesta_api.domain.item.dto.ItemResponseDTO;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ItemServiceTest {

    private static final User USER = User.builder().name("userTest").email("test@gmail.com").password("test").build();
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

        when(eventService.findByIdAndUser(1L, USER)).thenReturn(event);
        when(itemRepository.save(any(Item.class))).thenAnswer(invocation -> {
            Item item = invocation.getArgument(0);
            ReflectionTestUtils.setField(item, "id", 1L);
            return item;
        });

        ItemResponseDTO response = itemService.create(request, 1L, USER);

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

        when(eventService.findByIdAndUser(1L, USER)).thenThrow(new ResourceNotFoundException("Evento não encontrado."));

        ResourceNotFoundException e = assertThrows(ResourceNotFoundException.class, () ->
                itemService.create(request, 1L, USER)
        );

        assertEquals("Evento não encontrado.", e.getMessage());
        verify(itemRepository, never()).save(any(Item.class));
    }

    private Event buildEvent() {
        Event event = Event.builder()
                .clientName("clientTest")
                .user(USER)
                .contact("12345678900")
                .scheduledDate(LocalDate.now().plusDays(30))
                .build();
        ReflectionTestUtils.setField(event, "id", 1L);
        return event;
    }
}