package com.ab.authservice.service;

import com.ab.authservice.model.OrderBookUser;
import com.ab.authservice.repository.OrderBookUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private OrderBookUserRepository userRepository;

    @InjectMocks
    private UserService service;

    private OrderBookUser user;

    @BeforeEach
    void setUp() {
        user = new OrderBookUser();
        user.setUsername("login");
        user.setPasswordHash("hash");
    }

    @Test
    void givenUsernameWithSpacesAndUppercase_whenLoadUserByUsername_thenReturnsNormalizedUserDetails() {
        when(userRepository.findByUsername("login")).thenReturn(Optional.of(user));

        UserDetails details = service.loadUserByUsername("  LOGIN  ");

        assertThat(details).isNotNull();
        assertThat(details.getUsername()).isEqualTo("login");
        verify(userRepository).findByUsername("login");
    }

    @Test
    void givenUnknownUsername_whenLoadUserByUsername_thenThrowsUsernameNotFound() {
        when(userRepository.findByUsername("login")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.loadUserByUsername("login"))
                .isInstanceOf(UsernameNotFoundException.class);
    }

    @Test
    void givenExistingUsername_whenRegister_thenThrowsConflict409() {
        when(userRepository.existsByUsernameIgnoreCase("login")).thenReturn(true);
        assertThatThrownBy(() -> service.register(" login ", "pass"))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(ex -> assertThat(((ResponseStatusException) ex).getStatusCode().value()).isEqualTo(409));
        verify(userRepository, never()).save(any());
    }
}
