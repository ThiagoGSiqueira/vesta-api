package com.vesta.vesta_api.domain.item.mapper;

import com.vesta.vesta_api.domain.event.model.Event;
import com.vesta.vesta_api.domain.item.dto.ItemCreateDTO;
import com.vesta.vesta_api.domain.item.dto.ItemResponseDTO;
import com.vesta.vesta_api.domain.item.model.Item;
import org.springframework.stereotype.Component;

@Component
public class ItemMapper {
    public Item toEntity(ItemCreateDTO request, Event event) {
        return Item.builder().event(event).
                name(request.name()).
                unitPrice(request.unitPrice()).
                quantity(request.quantity()).
                build();
    }

    public ItemResponseDTO toResponseDto(Item request) {
        return new ItemResponseDTO(
                request.getId(),
                request.getName(),
                request.getUnitPrice(),
                request.getQuantity(),
                request.getSubtotal()
        );
    }
}
