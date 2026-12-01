package com.vesta.vesta_api.domain.event.model;

import com.vesta.vesta_api.domain.user.model.User;
import com.vesta.vesta_api.exception.BusinessRuleException;
import jakarta.persistence.*;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLRestriction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@NoArgsConstructor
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

    @PositiveOrZero
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 20)
    private String contact;

    @Column(nullable = false)
    private String contactLink;

    @Column(nullable = false)
    private LocalDate scheduledDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EventStatus status;

    private LocalDateTime deletedAt = null;

    @Builder
    public Event(String clientName, User user, String contact, LocalDate scheduledDate) {
        this.clientName = clientName;
        this.totalPrice = BigDecimal.ZERO;
        this.user = user;
        validateContactPattern(contact);
        this.contact = contact;
        this.contactLink = createContactLink(contact);
        validateScheduledDate(scheduledDate);
        this.scheduledDate = scheduledDate;
        this.status = EventStatus.QUOTE;
    }

    public void renameClient(String name) {
        if (name != null && !name.isBlank()) {
            this.clientName = name;
        }
    }

    public void changeContact(String contact) {
        if (contact != null && !contact.isBlank()) {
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

        if(!this.status.canTransitionTo(status)) {
            throw new BusinessRuleException(String.format("Você não pode alterar o status de %s para %s", this.status, status));
        }

        if(this.status == status) {
            throw new BusinessRuleException(String.format("O estado atual já é %s", status));
        }

        if(this.status == null) {
            throw new BusinessRuleException("A data não pode ser nula.");
        }

        this.status = status;
    }

    private String createContactLink(String contact) {
        return "wa.me/" + contact;
    }

    private void validateScheduledDate(LocalDate scheduledDate) {
        if (scheduledDate == null) {
            throw new BusinessRuleException("A data não pode ser nula.");
        }
        if (scheduledDate.isBefore(LocalDate.now())) {
            throw new BusinessRuleException("A data não pode ser no passado.");
        }
    }

    private void validateContactPattern(String contact) {
        if(contact == null) {
            throw new BusinessRuleException("O contato não pode ser nulo.");
        }
        if(!contact.matches("^[0-9]+$")) {
            throw new BusinessRuleException("O contato deve conter apenas números");
        }
    }
}
