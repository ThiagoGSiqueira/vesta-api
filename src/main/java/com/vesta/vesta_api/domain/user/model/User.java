package com.vesta.vesta_api.domain.user.model;

import com.vesta.vesta_api.exception.BusinessRuleException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.SQLRestriction;
import org.jspecify.annotations.NullMarked;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Getter

@NullMarked
@SQLRestriction("deleted_at IS NULL")
@Entity
@Table(name = "users")
public class User implements UserDetails {

    private static final Pattern EMAIL = Pattern.compile("^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    @Nullable
    private Instant passwordChangedAt;

    @Nullable
    private LocalDateTime deletedAt;

    private User(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = UserRole.ROLE_USER;
    }

    public static User create(String name, String email, String rawPassword, String encryptedPassword) {
        name = validateName(name);
        email = validateEmail(email);
        validatePassword(rawPassword);

        return new User(name, email, encryptedPassword);
    }

    public void renameClient(@Nullable String newName) {
        if (newName != null) {
            this.name = validateName(newName);
        }
    }

    public void changeEmail(@Nullable String newEmail) {
        if(newEmail != null) {
            this.email = validateEmail(newEmail);
        }
    }

    public void changePassword(String rawPassword, String encryptedPassword) {
        validatePassword(rawPassword);
        this.password = encryptedPassword;
        this.passwordChangedAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    }

    public void delete() {
        this.deletedAt = LocalDateTime.now();
    }

    private static String validateName(@Nullable String name) {
        name = (name == null) ? null : name.trim();

        if(name == null || name.isEmpty()) {
            throw new BusinessRuleException("O nome do usuário não pode ser vazio.");
        }
        if(name.length() < 3 || name.length() > 100) {
            throw new BusinessRuleException("O nome do usuário deve conter entre 3 e 100 caracteres.");
        }

        return name;
    }

    private static String validateEmail(@Nullable String email) {
        email = (email == null) ? null : email.trim().toLowerCase(Locale.ROOT);

        if(email == null  || email.isEmpty()) {
            throw new BusinessRuleException("O email não pode ser vazio.");
        }
        if(email.length() > 100) {
            throw new BusinessRuleException("O email deve conter no máximo 100 caracteres.");
        }
        if(!EMAIL.matcher(email).matches()) {
            throw new BusinessRuleException("Informe um endereço de e-mail válido.");
        }

        return email;
    }

    private static void validatePassword(@Nullable String rawPassword) {
        if(rawPassword == null  || rawPassword.isBlank()) {
            throw new BusinessRuleException("A senha não pode ser vazia.");
        }
        if(rawPassword.length() < 8 || rawPassword.length() > 100) {
            throw new BusinessRuleException("A senha deve conter entre 8 e 100 caracteres.");
        }
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(this.role.name()));
    }

    @Override
    public String getUsername() {
        return this.email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
