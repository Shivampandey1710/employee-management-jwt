package com.employee.repository;

import com.employee.entity.Role;
import com.employee.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("User Repository Tests")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    private User user;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
        user = User.builder()
                .username("testuser")
                .password("encodedPassword")
                .role(Role.USER)
                .build();
    }

    @Test
    @DisplayName("Should save user successfully")
    void shouldSaveUser() {
        User saved = userRepository.save(user);

        assertThat(saved).isNotNull();
        assertThat(saved.getId()).isGreaterThan(0);
        assertThat(saved.getUsername()).isEqualTo("testuser");
    }

    @Test
    @DisplayName("Should find user by username")
    void shouldFindByUsername() {
        userRepository.save(user);

        Optional<User> found = userRepository.findByUsername("testuser");

        assertThat(found).isPresent();
        assertThat(found.get().getUsername()).isEqualTo("testuser");
        assertThat(found.get().getRole()).isEqualTo(Role.USER);
    }

    @Test
    @DisplayName("Should return empty for non-existent username")
    void shouldReturnEmptyForNonExistentUsername() {
        Optional<User> found = userRepository.findByUsername("nonexistent");

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("Should check if username exists")
    void shouldCheckUsernameExists() {
        userRepository.save(user);

        assertThat(userRepository.existsByUsername("testuser")).isTrue();
        assertThat(userRepository.existsByUsername("otheruser")).isFalse();
    }

    @Test
    @DisplayName("Should save admin user")
    void shouldSaveAdminUser() {
        User admin = User.builder()
                .username("admin")
                .password("encodedPassword")
                .role(Role.ADMIN)
                .build();

        User saved = userRepository.save(admin);

        assertThat(saved.getRole()).isEqualTo(Role.ADMIN);
    }
}
