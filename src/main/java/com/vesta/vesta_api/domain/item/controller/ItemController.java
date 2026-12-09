package com.vesta.vesta_api.domain.item.controller;

import com.vesta.vesta_api.domain.item.dto.ItemCreateDTO;
import com.vesta.vesta_api.domain.item.dto.ItemResponseDTO;
import com.vesta.vesta_api.domain.item.dto.ItemUpdateDTO;
import com.vesta.vesta_api.domain.item.service.ItemService;
import com.vesta.vesta_api.domain.user.model.User;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor

@RequestMapping("/api/v1/events")
@RestController
public class ItemController {

    private final ItemService itemService;

    @PostMapping("{eventId}/items")
    public ResponseEntity<ItemResponseDTO> create(@Valid @RequestBody ItemCreateDTO request, @PathVariable Long eventId,  @AuthenticationPrincipal User user) {
        ItemResponseDTO response = itemService.create(request, eventId, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("{eventId}/items")
    public ResponseEntity<List<ItemResponseDTO>> getByEventId(@PathVariable Long eventId, @AuthenticationPrincipal User user) {
        List<ItemResponseDTO> response = itemService.findAllByEventId(eventId, user);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("{eventId}/items/{itemId}")
    public ResponseEntity<ItemResponseDTO> update(@Valid @RequestBody ItemUpdateDTO request, @PathVariable Long eventId, @PathVariable Long itemId, @AuthenticationPrincipal User user) {
        ItemResponseDTO response = itemService.update(request, eventId, itemId, user);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("{eventId}/items/{itemId}")
    public ResponseEntity<Void> delete(@PathVariable Long eventId, @PathVariable Long itemId, @AuthenticationPrincipal User user) {
        itemService.delete(eventId, itemId, user);

        return ResponseEntity.noContent().build();
    }
 }
