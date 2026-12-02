package com.vesta.vesta_api.domain.item.repository;

import com.vesta.vesta_api.domain.item.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long> {
}
