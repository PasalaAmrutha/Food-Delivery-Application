package com.projectfood.service;

import com.projectfood.entity.User;
import com.projectfood.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository repo;

    @InjectMocks
    private UserServiceImpl service;

    private User user() {
        User u = new User();
        u.setId(1L);
        u.setName("amrutha");
        u.setEmail("a@b.com");
        u.setPassword("pw");
        u.setPhone("999");
        u.setLocation("loc");
        u.setCity("Hyd");
        return u;
    }

    @Test
    void register_success() {
        User u = user();
        when(repo.existsByName("amrutha")).thenReturn(false);
        when(repo.existsByEmail("a@b.com")).thenReturn(false);
        when(repo.save(u)).thenReturn(u);

        User saved = service.register(u);
        assertEquals("amrutha", saved.getName());
        verify(repo).save(u);
    }

    @Test
    void register_fails_whenUserExists() {
        User u = user();
        when(repo.existsByName("amrutha")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.register(u));
        assertEquals("User exists", ex.getMessage());
        verify(repo, never()).save(any());
    }

    @Test
    void register_fails_whenEmailExists() {
        User u = user();
        when(repo.existsByName("amrutha")).thenReturn(false);
        when(repo.existsByEmail("a@b.com")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> service.register(u));
        assertEquals("Email exists", ex.getMessage());
        verify(repo, never()).save(any());
    }

    @Test
    void login_success() {
        when(repo.findByNameAndPassword("amrutha", "pw")).thenReturn(Optional.of(user()));
        User logged = service.login("amrutha", "pw");
        assertNotNull(logged);
    }

    @Test
    void login_fails_invalidCredentials() {
        when(repo.findByNameAndPassword("amrutha", "wrong")).thenReturn(Optional.empty());
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.login("amrutha", "wrong"));
        assertEquals("Invalid credentials", ex.getMessage());
    }
    @Test
    void testValidPhone() {
        User u = new User();
        u.setPhone("9876543210");
        assertTrue(u.getPhone().matches("^[0-9]{10}$"));
    }

    @Test
    void testInvalidPhone() {
        User u = new User();
        u.setPhone("12345");
        assertFalse(u.getPhone().matches("^[0-9]{10}$"));
    }

    @Test
    void testValidEmail() {
        User u = new User();
        u.setEmail("test@gmail.com");
        assertTrue(u.getEmail().matches("^[a-zA-Z0-9._%+-]+@gmail\\.com$"));
    }

    @Test
    void testInvalidEmail() {
        User u = new User();
        u.setEmail("test@yahoo.com");
        assertFalse(u.getEmail().matches("^[a-zA-Z0-9._%+-]+@gmail\\.com$"));
    }

    @Test
    void testValidPassword() {
        User u = new User();
        u.setPassword("Abc@1234");
        assertTrue(u.getPassword().matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$&]).{8,12}$"));
    }

    @Test
    void testInvalidPassword() {
        User u = new User();
        u.setPassword("abc123");
        assertFalse(u.getPassword().matches("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$&]).{8,12}$"));
    }

    @Test
    void testAllFieldsEntered() {
        User u = new User();
        u.setName("John");
        u.setEmail("john@gmail.com");
        u.setPassword("Abc@1234");
        u.setPhone("9876543210");
        u.setCity("City");
        u.setLocation("Location");

        assertNotNull(u.getName());
        assertNotNull(u.getEmail());
        assertNotNull(u.getPassword());
        assertNotNull(u.getPhone());
        assertNotNull(u.getCity());
        assertNotNull(u.getLocation());
    }
}
