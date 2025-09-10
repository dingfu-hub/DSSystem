package com.globalfashion.service.impl;

import com.globalfashion.entity.User;
import com.globalfashion.entity.UserProfile;
import com.globalfashion.repository.UserRepository;
import com.globalfashion.repository.UserProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * UserServiceImpl单元测试
 * 
 * @author Global Fashion Team
 * @version 1.0.0
 */
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;
    
    @Mock
    private UserProfileRepository userProfileRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;
    private UserProfile testUserProfile;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .phone("13800138000")
                .password("encoded_password")
                .nickname("Test User")
                .status(User.UserStatus.ACTIVE)
                .isEmailVerified(true)
                .isPhoneVerified(false)
                .createdAt(LocalDateTime.now())
                .build();

        testUserProfile = UserProfile.builder()
                .id(1L)
                .userId(1L)
                .firstName("Test")
                .lastName("User")
                .gender(UserProfile.Gender.MALE)
                .birthDate(LocalDate.of(1990, 1, 1))
                .country("China")
                .city("Beijing")
                .build();
    }

    @Test
    void testCreateUser_Success() {
        // Given
        User newUser = User.builder()
                .username("newuser")
                .email("new@example.com")
                .password("raw_password")
                .build();
        
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("raw_password")).thenReturn("encoded_password");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        User result = userService.createUser(newUser);

        // Then
        assertNotNull(result);
        verify(userRepository).existsByUsername("newuser");
        verify(userRepository).existsByEmail("new@example.com");
        verify(passwordEncoder).encode("raw_password");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testCreateUser_DuplicateUsername_ThrowsException() {
        // Given
        User newUser = User.builder()
                .username("testuser")
                .email("new@example.com")
                .password("password")
                .build();
        
        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        // When & Then
        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> userService.createUser(newUser));
        assertTrue(exception.getMessage().contains("用户名已存在"));
        
        verify(userRepository).existsByUsername("testuser");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void testGetUserById_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));

        // When
        Optional<User> result = userService.getUserById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals("testuser", result.get().getUsername());
        verify(userRepository).findById(1L);
    }

    @Test
    void testUpdateUser_Success() {
        // Given
        User updatedUser = User.builder()
                .nickname("Updated Nickname")
                .phone("13900139000")
                .build();
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        User result = userService.updateUser(1L, updatedUser);

        // Then
        assertNotNull(result);
        verify(userRepository).findById(1L);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testChangePassword_Success() {
        // Given
        String oldPassword = "old_password";
        String newPassword = "new_password";
        
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(oldPassword, testUser.getPassword())).thenReturn(true);
        when(passwordEncoder.encode(newPassword)).thenReturn("new_encoded_password");
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        userService.changePassword(1L, oldPassword, newPassword);

        // Then
        verify(userRepository).findById(1L);
        verify(passwordEncoder).matches(oldPassword, testUser.getPassword());
        verify(passwordEncoder).encode(newPassword);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testActivateUser_Success() {
        // Given
        testUser.setStatus(User.UserStatus.INACTIVE);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        userService.activateUser(1L);

        // Then
        verify(userRepository).findById(1L);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testVerifyEmail_Success() {
        // Given
        testUser.setIsEmailVerified(false);
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        userService.verifyEmail(1L);

        // Then
        verify(userRepository).findById(1L);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testGetAllUsers_Success() {
        // Given
        Page<User> userPage = new PageImpl<>(Arrays.asList(testUser));
        when(userRepository.findAll(any(PageRequest.class))).thenReturn(userPage);

        // When
        Page<User> result = userService.getAllUsers(PageRequest.of(0, 10));

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(userRepository).findAll(any(PageRequest.class));
    }

    @Test
    void testSearchUsers_Success() {
        // Given
        String keyword = "test";
        Page<User> userPage = new PageImpl<>(Arrays.asList(testUser));
        when(userRepository.findByUsernameContainingOrEmailContainingOrNicknameContaining(
                eq(keyword), eq(keyword), eq(keyword), any(PageRequest.class)))
                .thenReturn(userPage);

        // When
        Page<User> result = userService.searchUsers(keyword, PageRequest.of(0, 10));

        // Then
        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(userRepository).findByUsernameContainingOrEmailContainingOrNicknameContaining(
                eq(keyword), eq(keyword), eq(keyword), any(PageRequest.class));
    }

    @Test
    void testUpdateLastLoginTime_Success() {
        // Given
        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(userRepository.save(any(User.class))).thenReturn(testUser);

        // When
        userService.updateLastLoginTime(1L);

        // Then
        verify(userRepository).findById(1L);
        verify(userRepository).save(any(User.class));
    }
}