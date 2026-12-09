package com.project1.backend.user;

import com.project1.backend.User.UserRepository;
import com.project1.backend.User.UserServiceImp;
import com.project1.backend.User.Users;
import com.project1.backend.User.dto.*;
import com.project1.backend.User.mapper.UserMapper;
import com.project1.backend.exception.BadRequestException;
import com.project1.backend.exception.DuplicateResourceException;
import com.project1.backend.exception.ResourceNotFoundException;
import com.project1.backend.util.SecurityUtils;
import jakarta.persistence.OptimisticLockException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceImpTest {

    private static final String EMAIL = "test@example.com";
    private static final String NEW_EMAIL = "new@example.com";

    @Mock
    private UserRepository userRepository;
    @Mock
    private UserMapper userMapper;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImp userService;

    private Users user;
    private UserResponse dto;

    @BeforeEach
    void setUp() {
        user = Users.builder()
                .id(1L)
                .firstName("Juan")
                .lastName("Cruz")
                .email(EMAIL)
                .password("old-hash")
                .isDeleted(false)
                .version(0L)
                .build();

        dto = UserResponse.builder().build();
    }



    @Test
    void getAllUsers_shouldReturnAllUsers() {
        Pageable pageable = PageRequest.of(0, 10);
        when(userRepository.findAll(
                ArgumentMatchers.<Specification<Users>>any(), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(user), pageable, 1));
        when(userMapper.toResponse(user)).thenReturn(dto);

        Page<UserResponse> result = userService.getAllUsers(null, null, pageable);

        assertEquals(1, result.getTotalElements());
        assertSame(dto, result.getContent().get(0));
    }

    @Test
    void getUserById_shouldReturnUser() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userMapper.toResponse(user)).thenReturn(dto);

        assertSame(dto, userService.getUserById(1L));

        verify(userRepository,times(1)).findById(1L);
    }

    @Test
    void getUserById_shouldThrowWhenNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> userService.getUserById(999L));
    }



    private CreateUserRequest createRequest(String password, String confirmPassword) {
        return CreateUserRequest.builder()
                .email(EMAIL)
                .password(password)
                .confirmPassword(confirmPassword)
                .build();
    }

    @Test
    void createUser_shouldEncodePasswordAndSave() {
        CreateUserRequest request = createRequest("secret123", "secret123");
        user.setPassword("secret123");

        when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
        when(userMapper.toEntity(request)).thenReturn(user);
        when(passwordEncoder.encode("secret123")).thenReturn("new-hash");
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(dto);

        assertSame(dto, userService.createUser(request));
        assertEquals("new-hash", user.getPassword());
        verify(userRepository).save(user);
    }

    @Test
    void createUser_shouldThrowWhenEmailExists() {
        when(userRepository.existsByEmail(EMAIL)).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> userService.createUser(createRequest("secret123", "secret123")));

        verify(userRepository, never()).save(any());
    }

    @Test
    void createUser_shouldThrowWhenPasswordsDoNotMatch() {
        when(userRepository.existsByEmail(EMAIL)).thenReturn(false);

        assertThrows(BadRequestException.class,
                () -> userService.createUser(createRequest("secret123", "different")));

        verify(userRepository, never()).save(any());
    }


    private UpdateProfileRequest updateProfileRequest() {
        return UpdateProfileRequest.builder()
                .firstName("Pedro")
                .middleName("S")
                .lastName("Santos")
                .build();
    }
    private UpdateUserRequest updateRequest(Long version) {
        return UpdateUserRequest.builder()
                .firstName("Pedro")
                .middleName("S")
                .lastName("Santos")
                .email(NEW_EMAIL)
                .version(version)
                .build();
    }


    @Test
    void updateUser_shouldUpdateFields() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailAndIdNot(NEW_EMAIL, 1L)).thenReturn(false);
        when(userRepository.save(user)).thenReturn(user);
        when(userMapper.toResponse(user)).thenReturn(dto);

        assertSame(dto, userService.updateUser(updateRequest(0L), 1L));
        assertEquals("Pedro", user.getFirstName());
        assertEquals("S", user.getMiddleName());
        assertEquals("Santos", user.getLastName());
        assertEquals(NEW_EMAIL, user.getEmail());
    }

    @Test
    void updateUser_shouldThrowWhenNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> userService.updateUser(updateRequest(0L), 999L));
    }

    @Test
    void updateUser_shouldThrowWhenVersionIsStale() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        assertThrows(OptimisticLockException.class,
                () -> userService.updateUser(updateRequest(1L), 1L));

        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_shouldThrowWhenEmailExists() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.existsByEmailAndIdNot(NEW_EMAIL, 1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> userService.updateUser(updateRequest(0L), 1L));

        verify(userRepository, never()).save(any());
    }


    @Test
    void deleteUserById_shouldSoftDelete() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.deleteUserById(1L);

        assertTrue(user.isDeleted());
        verify(userRepository).save(user);
    }

    @Test
    void deleteUserById_shouldThrowWhenNotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> userService.deleteUserById(999L));

        verify(userRepository, never()).save(any());
    }


    private MockedStatic<SecurityUtils> loggedIn() {
        MockedStatic<SecurityUtils> security = mockStatic(SecurityUtils.class);
        security.when(SecurityUtils::getCurrentUser).thenReturn(EMAIL);
        return security;
    }

    @Test
    void updateUserProfile_shouldUpdateNames() {
        UpdateProfileRequest request = updateProfileRequest();

        try (MockedStatic<SecurityUtils> security = loggedIn()) {
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toResponse(user)).thenReturn(dto);

            assertSame(dto, userService.updateUserProfile(request));
        }

        assertEquals("Pedro", user.getFirstName());
        assertEquals("Santos", user.getLastName());
        assertEquals(EMAIL, user.getEmail());
    }

    @Test
    void updateUserEmail_shouldChangeEmail() {
        ChangeEmailRequest request = ChangeEmailRequest.builder().email(NEW_EMAIL).build();

        try (MockedStatic<SecurityUtils> security = loggedIn()) {
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
            when(userRepository.existsByEmailAndIdNot(NEW_EMAIL, 1L)).thenReturn(false);
            when(userRepository.save(user)).thenReturn(user);
            when(userMapper.toResponse(user)).thenReturn(dto);

            assertSame(dto, userService.updateUserEmail(request));
        }

        assertEquals(NEW_EMAIL, user.getEmail());
    }

    @Test
    void updateUserEmail_shouldThrowWhenEmailExists() {
        ChangeEmailRequest request = ChangeEmailRequest.builder().email(NEW_EMAIL).build();

        try (MockedStatic<SecurityUtils> security = loggedIn()) {
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
            when(userRepository.existsByEmailAndIdNot(NEW_EMAIL, 1L)).thenReturn(true);

            assertThrows(DuplicateResourceException.class,
                    () -> userService.updateUserEmail(request));
        }

        verify(userRepository, never()).save(any());
    }

    private ChangePasswordRequest passwordRequest(String confirmPassword) {
        return ChangePasswordRequest.builder()
                .currentPassword("current123")
                .newPassword("newpass123")
                .confirmPassword(confirmPassword)
                .build();
    }

    @Test
    void updateUserPassword_shouldSaveEncodedPassword() {
        try (MockedStatic<SecurityUtils> security = loggedIn()) {
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
            when(passwordEncoder.matches("current123", "old-hash")).thenReturn(true);
            when(passwordEncoder.encode("newpass123")).thenReturn("new-hash");

            userService.updateUserPassword(passwordRequest("newpass123"));
        }

        assertEquals("new-hash", user.getPassword());
        verify(userRepository).save(user);
    }

    @Test
    void updateUserPassword_shouldThrowWhenCurrentPasswordIsWrong() {
        try (MockedStatic<SecurityUtils> security = loggedIn()) {
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
            when(passwordEncoder.matches("current123", "old-hash")).thenReturn(false);

            assertThrows(BadRequestException.class,
                    () -> userService.updateUserPassword(passwordRequest("newpass123")));
        }

        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUserPassword_shouldThrowWhenConfirmationDoesNotMatch() {
        try (MockedStatic<SecurityUtils> security = loggedIn()) {
            when(userRepository.findByEmail(EMAIL)).thenReturn(Optional.of(user));
            when(passwordEncoder.matches("current123", "old-hash")).thenReturn(true);

            assertThrows(BadRequestException.class,
                    () -> userService.updateUserPassword(passwordRequest("different")));
        }

        verify(userRepository, never()).save(any());
    }
}
