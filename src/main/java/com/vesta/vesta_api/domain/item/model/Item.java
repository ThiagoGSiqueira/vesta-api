package com.vesta.vesta_api.domain.item.model;

import com.vesta.vesta_api.domain.event.model.Event;
import com.vesta.vesta_api.exception.BusinessRuleException;
import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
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

    private Item(Event event, String name, BigDecimal unitPrice, Integer quantity) {
        this.event = event;
        this.name = name;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public static Item create(Event event, String name, BigDecimal unitPrice, Integer quantity) {
        if (event == null) {
            throw new BusinessRuleException("O evento não pode ser nulo.");
        }

        name = validateName(name);

        validateUnitPrice(unitPrice);

        quantity = validateQuantity(quantity);

        return new Item(event, name, unitPrice, quantity);
     }

     public void renameItem(String newName) {
        if(newName != null) {
            this.name = validateName(newName);
        }
     }

     public void changeUnitPrice(BigDecimal unitPrice) {
        if (unitPrice != null) {
            validateUnitPrice(unitPrice);
            this.unitPrice = unitPrice;
        }
     }

     public void changeQuantity(Integer quantity) {
        if (quantity != null) {
            validateQuantity(quantity);
            this.quantity = quantity;
        }
     }

    public BigDecimal getSubtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    private static String validateName(String name) {

        String cleanName = (name == null) ? null : name.trim();

        if(cleanName == null || cleanName.isEmpty()) {
            throw new BusinessRuleException("O nome do item não pode ser vazio.");
        }
        if(cleanName.length() < 3 || cleanName.length() > 150) {
            throw new BusinessRuleException("O nome do item deve conter entre 3 e 150 caracteres.");
        }

        return cleanName;
    }

    private static void validateUnitPrice(BigDecimal unitPrice) {
        if(unitPrice == null) {
            throw new BusinessRuleException("O preço unitário não pode ser vazio.");
        }
        if(unitPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("O valor deve ser igual ou maior que zero.");
        }
    }

    private static Integer validateQuantity(Integer quantity) {
        if(quantity == null) {
            return 1;
        }

        if(quantity <= 0) {
            throw new BusinessRuleException("A quantidade deve ser maior que zero.");
        }
        return quantity;
    }
}
