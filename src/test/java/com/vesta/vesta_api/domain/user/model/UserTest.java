package com.vesta.vesta_api.domain.user.model;

import com.vesta.vesta_api.exception.BusinessRuleException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

public class UserTest {

    private static final String NAME = "test";
    private static final String EMAIL = "test@gmail.com";
    private static final String RAW_PASSWORD = "rawPassword";
    private static final String ENCRYPTED_PASSWORD = "encryptedPassword";

    @Test
    void shouldCreateUser() {
        User user = User.create(" test ", "TEST@gmail.com", RAW_PASSWORD, ENCRYPTED_PASSWORD);

        assertEquals(NAME, user.getName());
        assertEquals(EMAIL, user.getEmail());
        assertEquals(ENCRYPTED_PASSWORD, user.getPassword());
    }

    @ParameterizedTest
    @MethodSource("invalidNameProvider")
    void shouldThrowBusinessExceptionWhenInvalidName(String invalidName) {
        assertThrows(BusinessRuleException.class, () -> User.create(invalidName, EMAIL, RAW_PASSWORD, ENCRYPTED_PASSWORD));
    }

    @ParameterizedTest
    @MethodSource("invalidEmailProvider")
    void shouldThrowBusinessExceptionWhenInvalidEmail(String invalidEmail) {
        assertThrows(BusinessRuleException.class, () -> User.create(NAME, invalidEmail, RAW_PASSWORD, ENCRYPTED_PASSWORD));
    }

    @ParameterizedTest
    @MethodSource("invalidPasswordProvider")
    void shouldThrowBusinessExceptionWhenInvalidPassword(String invalidPassword) {
        assertThrows(BusinessRuleException.class, () -> User.create(NAME, EMAIL, invalidPassword, ENCRYPTED_PASSWORD));
    }

    @Test
    void shouldUpdateName() {
        User user = User.create(NAME, EMAIL, RAW_PASSWORD, ENCRYPTED_PASSWORD);

        user.rename("newName");

        assertEquals("newName", user.getName());
    }

    @Test
    void shouldNotUpdateNameWhenNewNameIsNull() {
        User user = User.create(NAME, EMAIL, RAW_PASSWORD, ENCRYPTED_PASSWORD);

        user.rename(null);

        assertEquals(NAME, user.getName());
    }

    @Test
    void shouldUpdateEmail() {
        User user = User.create(NAME, EMAIL, RAW_PASSWORD, ENCRYPTED_PASSWORD);

        user.changeEmail("NEWTEST@email.com");

        assertEquals("newtest@email.com", user.getEmail());
    }

    @Test
    void shouldNotUpdateEmailWhenNewEmailIsNull() {
        User user = User.create(NAME, EMAIL, RAW_PASSWORD, ENCRYPTED_PASSWORD);

        user.changeEmail(null);

        assertEquals(EMAIL, user.getEmail());
    }

    @Test
    void shouldUpdatePassword() {
        User user = User.create(NAME, EMAIL, RAW_PASSWORD, ENCRYPTED_PASSWORD);

        user.changePassword("newRawPassword", "newEncryptedPassword");

        assertEquals("newEncryptedPassword", user.getPassword());
    }

    @Test
    void shouldDeleteUser(){
        User user = User.create(NAME, EMAIL, RAW_PASSWORD, ENCRYPTED_PASSWORD);

        user.delete();

        assertNotNull(user.getDeletedAt());
    }

    private static Stream<String> invalidNameProvider() {
        return Stream.of(
                null,
                "",
                " ",
                "ab",
                "a".repeat(101)
        );
    }

    private static Stream<String> invalidEmailProvider() {
        return Stream.of(
                null,
                "",
                " ",
                "a".repeat(101)+"@test.com",
                "emailwhithoutatsign"
        );
    }

    private static Stream<String> invalidPasswordProvider() {
        return Stream.of(
                null,
                "",
                " ",
                "123",
                "a".repeat(101)
        );
    }

}
