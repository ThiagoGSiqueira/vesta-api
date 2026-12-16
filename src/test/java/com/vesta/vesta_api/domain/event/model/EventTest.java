package com.vesta.vesta_api.domain.event.model;

import com.vesta.vesta_api.domain.user.model.User;
import com.vesta.vesta_api.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class EventTest {

    private static final User USER = User.create("userTest", "test@gmail.com", "rawPassword", "encryptedPassword");
    private static final String CLIENT_NAME = "clientTest";
    private static final String CONTACT = "12345678900";
    private static final LocalDate SCHEDULED_DATE = LocalDate.now().plusDays(30);

    @Test
    void shouldCreateEvent() {
        Event event = Event.create(CLIENT_NAME, USER, CONTACT, SCHEDULED_DATE);

        assertEquals(CLIENT_NAME, event.getClientName());
        assertEquals(USER.getEmail(), event.getUser().getEmail());
        assertEquals(CONTACT, event.getContact());
        assertEquals(SCHEDULED_DATE, event.getScheduledDate());
    }

    @ParameterizedTest
    @MethodSource("invalidClientNameProvider")
    void shouldThrowBusinessExceptionWhenInvalidClientName(String invalidName) {
        assertThrows(BusinessRuleException.class, () -> Event.create(invalidName, USER, CONTACT, SCHEDULED_DATE));
    }

    @Test
    void shouldThrowBusinessExceptionWhenUserIsNull() {
        assertThrows(BusinessRuleException.class, () -> Event.create(CLIENT_NAME, null, CONTACT, SCHEDULED_DATE));
    }

    @ParameterizedTest
    @MethodSource("invalidContactProvider")
    void shouldThrowBusinessExceptionWhenInvalidContact(String invalidContact) {
        assertThrows(BusinessRuleException.class, () -> Event.create(CLIENT_NAME, USER, invalidContact, SCHEDULED_DATE));
    }

    @ParameterizedTest
    @MethodSource("invalidDateProvider")
    void shouldThrowBusinessExceptionWhenInvalidDate(LocalDate invalidDate) {
        assertThrows(BusinessRuleException.class, () -> Event.create(CLIENT_NAME, USER, CONTACT, invalidDate));
    }

    @Test
    void shouldUpdateClientName() {
        Event event = Event.create(CLIENT_NAME, USER, CONTACT, SCHEDULED_DATE);

        event.renameClient("newName");

        assertEquals("newName", event.getClientName());
    }

    @Test
    void shouldNotUpdateWhenNewNameIsNull() {
        Event event = Event.create(CLIENT_NAME, USER, CONTACT, SCHEDULED_DATE);

        event.renameClient(null);

        assertEquals(CLIENT_NAME, event.getClientName());
    }

    @Test
    void shouldUpdateContact() {
        Event event = Event.create(CLIENT_NAME, USER, CONTACT, SCHEDULED_DATE);

        event.changeContact("12345678910");

        assertEquals("12345678910", event.getContact());
    }

    @Test
    void shouldNotUpdateWhenNewContactIsNull() {
        Event event = Event.create(CLIENT_NAME, USER, CONTACT, SCHEDULED_DATE);

        event.changeContact(null);

        assertEquals(CONTACT, event.getContact());
    }

    @Test
    void shouldReschedule() {
        Event event = Event.create(CLIENT_NAME, USER, CONTACT, SCHEDULED_DATE);
        LocalDate newDate = LocalDate.now().plusYears(1);
        event.reschedule(LocalDate.now().plusYears(1));

        assertEquals(newDate, event.getScheduledDate());
    }

    @Test
    void shouldNotReschedule() {
        Event event = Event.create(CLIENT_NAME, USER, CONTACT, SCHEDULED_DATE);

        event.reschedule(null);

        assertEquals(SCHEDULED_DATE, event.getScheduledDate());
    }

    @Test
    void shouldDeleteUser() {
        Event event = Event.create(CLIENT_NAME, USER, CONTACT, SCHEDULED_DATE);

        event.delete();

        assertNotNull(event.getDeletedAt());
    }

    @ParameterizedTest
    @MethodSource("validStatusTransitionsProvider")
    void shouldChangeStatus(EventStatus currentStatus, EventStatus newStatus) {
        Event event = createEventWithStatus(currentStatus);

        event.changeStatus(newStatus);

        assertEquals(newStatus, event.getStatus());
    }

    @ParameterizedTest
    @MethodSource("invalidStatusTransitionProvider")
    void shouldThrowBusinessRuleExceptionWhenStatusTransitionIsInvalid(EventStatus currentStatus, EventStatus newStatus) {
        Event event = createEventWithStatus(currentStatus);

        assertThrows(BusinessRuleException.class, () -> event.changeStatus(newStatus));
    }

    @Test
    void shouldRecalculateTotalPrice() {
        Event event = Event.create(CLIENT_NAME, USER, CONTACT, SCHEDULED_DATE);

        event.recalculateTotalPrice(BigDecimal.valueOf(100.00));

        assertEquals(BigDecimal.valueOf(100.00), event.getTotalPrice());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"-1"})
    void shouldThrowBusinessRuleExceptionWhenInvalidTotalPrice(BigDecimal totalPrice) {
        Event event = Event.create(CLIENT_NAME, USER, CONTACT, SCHEDULED_DATE);

        assertThrows(BusinessRuleException.class, () -> event.recalculateTotalPrice(totalPrice));
    }

    private static Stream<String> invalidClientNameProvider() {
        return Stream.of(
                null,
                "",
                "   ",
                "ab",
                "ab".repeat(101)
        );
    }

    private static Stream<String> invalidContactProvider() {
        return Stream.of(
                null,
                "",
                "   ",
                "1".repeat(10),
                "1".repeat(12),
                "1199999999a"
        );
    }

    private static Stream<LocalDate> invalidDateProvider() {
        return Stream.of(
                null,
                LocalDate.of(2020, 1, 1)
        );
    }

    private static Stream<Arguments> invalidStatusTransitionProvider() {
        return Stream.of(
                Arguments.of(EventStatus.QUOTE, EventStatus.COMPLETED),
                Arguments.of(EventStatus.CONFIRMED, EventStatus.QUOTE),
                Arguments.of(EventStatus.COMPLETED, EventStatus.CANCELED),
                Arguments.of(EventStatus.COMPLETED, EventStatus.QUOTE),
                Arguments.of(EventStatus.COMPLETED, EventStatus.CONFIRMED),
                Arguments.of(EventStatus.CANCELED, EventStatus.COMPLETED),
                Arguments.of(EventStatus.CANCELED, EventStatus.QUOTE),
                Arguments.of(EventStatus.CANCELED, EventStatus.CONFIRMED),
                Arguments.of(EventStatus.QUOTE, EventStatus.QUOTE),
                Arguments.of(EventStatus.CONFIRMED, EventStatus.CONFIRMED),
                Arguments.of(EventStatus.COMPLETED, EventStatus.COMPLETED),
                Arguments.of(EventStatus.CANCELED, EventStatus.CANCELED)
        );
    }

    private static Stream<Arguments> validStatusTransitionsProvider() {
        return Stream.of(
                Arguments.of(EventStatus.QUOTE, EventStatus.CONFIRMED),
                Arguments.of(EventStatus.QUOTE, EventStatus.CANCELED),
                Arguments.of(EventStatus.CONFIRMED, EventStatus.COMPLETED),
                Arguments.of(EventStatus.CONFIRMED, EventStatus.CANCELED)
        );
    }

    private Event createEventWithStatus(EventStatus currentStatus) {
        Event event = Event.create(CLIENT_NAME, USER, CONTACT, SCHEDULED_DATE);

        ReflectionTestUtils.setField(event, "status", currentStatus);

        return event;
    }
}
