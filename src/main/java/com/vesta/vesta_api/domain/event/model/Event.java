package com.vesta.vesta_api.domain.event.model;

import com.vesta.vesta_api.domain.user.model.User;
import com.vesta.vesta_api.exception.BusinessRuleException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter

@SQLRestriction("deleted_at IS NULL")
@Entity
@Table(name = "events")
public class Event {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String clientName;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 11)
    private String contact;

    @Column(nullable = false)
    private String contactLink;

    @Column(nullable = false)
    private LocalDate scheduledDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventStatus status;

    private LocalDateTime deletedAt = null;

    private Event (String clientName, User user, String contact, LocalDate scheduledDate) {
        this.clientName = clientName;
        this.totalPrice = BigDecimal.ZERO;
        this.user = user;
        this.contact = contact;
        this.contactLink = createContactLink(contact);
        this.scheduledDate = scheduledDate;
        this.status = EventStatus.QUOTE;
    }

    public static Event create(String clientName, User user, String contact, LocalDate scheduledDate) {
        clientName = validateClientName(clientName);
        if (user == null) {
            throw new BusinessRuleException("O evento deve pertencer a um usuário.");
        }
        validateContactPattern(contact);
        validateScheduledDate(scheduledDate);
        return new Event(clientName, user, contact, scheduledDate);
    }

    public void renameClient(String newName) {
        if(newName != null) {
            this.clientName = validateClientName(newName);
        }
    }

    public void changeContact(String contact) {
        if (contact != null) {
            validateContactPattern(contact);
            this.contact = contact;
            this.contactLink = createContactLink(contact);
        }
    }

    public void reschedule(LocalDate scheduledDate) {
        if (scheduledDate != null) {
            validateScheduledDate(scheduledDate);
            this.scheduledDate = scheduledDate;
        }
    }

    public void delete() {
        this.deletedAt = LocalDateTime.now();
    }

    public void changeStatus(EventStatus status) {

        if(this.status == null) {
            throw new BusinessRuleException("A status não pode ser nulo.");
        }

        if(!this.status.canTransitionTo(status)) {
            throw new BusinessRuleException(String.format("Você não pode alterar o status de %s para %s", this.status, status));
        }

        if(this.status == status) {
            throw new BusinessRuleException(String.format("O estado atual já é %s", status));
        }

        this.status = status;
    }

    public void recalculateTotalPrice(BigDecimal totalPrice) {
        if (totalPrice == null || totalPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessRuleException("O valor total do evento não pode ser nulo ou negativo.");
        }
        this.totalPrice = totalPrice;
    }

    private static String createContactLink(String contact) {
        return "wa.me/" + contact;
    }

    private static String validateClientName(String name) {
        name =  (name == null)? null : name.trim();

        if(name == null || name.isEmpty()) {
            throw new BusinessRuleException("O nome do cliente não pode ser vazio.");
        }
        if(name.length() < 3 || name.length() > 100) {
            throw new BusinessRuleException("O nome do cliente deve conter entre 3 e 100 caracteres.");
        }

        return name;
    }

    private static void validateScheduledDate(LocalDate scheduledDate) {
        if (scheduledDate == null) {
            throw new BusinessRuleException("A data não pode ser nula.");
        }
        if (scheduledDate.isBefore(LocalDate.now())) {
            throw new BusinessRuleException("A data não pode ser no passado.");
        }
    }

    private static void validateContactPattern(String contact) {
        if(contact == null || contact.isBlank()) {
            throw new BusinessRuleException("O contato não pode ser vazio.");
        }
        if(contact.length() != 11) {
            throw new BusinessRuleException("O contato deve ter 11 caracteres.");
        }
        if(!contact.matches("^[0-9]+$")) {
            throw new BusinessRuleException("O contato deve conter apenas números.");
        }
    }
}
