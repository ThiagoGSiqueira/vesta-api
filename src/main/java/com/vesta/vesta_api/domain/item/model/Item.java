package com.vesta.vesta_api.domain.item.model;

import com.vesta.vesta_api.domain.event.model.Event;
import com.vesta.vesta_api.exception.BusinessRuleException;
import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@NoArgsConstructor
@Getter

@Entity
@Table(name = "items")
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Column(nullable = false, length = 150)
    private String name;

    @PositiveOrZero
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private Integer quantity = 1;

    @Builder
    public Item(Event event, String name, BigDecimal unitPrice, Integer quantity) {
        this.event = event;
        this.name = name;
        this.unitPrice = unitPrice;
        if (quantity == null) {
            quantity = 1;
        } else if (quantity < 1) {
            throw new BusinessRuleException("A quantidade deve ser maior que zero.");
        }
        this.quantity = quantity;
    }

    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
