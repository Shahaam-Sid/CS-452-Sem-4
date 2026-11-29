package com.shahaam.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.access.AccessDeniedException;

import com.shahaam.equipend.auth.AuthService;
import com.shahaam.equipend.auth.CredentialsUpdateResponseDTO;
import com.shahaam.equipend.auth.EmailUpdateRequestDTO;
import com.shahaam.equipend.auth.NameUpdateRequestDTO;
import com.shahaam.equipend.auth.PasswordUpdateRequestDTO;
import com.shahaam.equipend.auth.User;
import com.shahaam.equipend.auth.UserRepository;
import com.shahaam.equipend.auth.UsernameUpdateRequestDTO;
import com.shahaam.equipend.config.JwtService;
import com.shahaam.equipend.exceptions.InvalidPasswordException;
import com.shahaam.equipend.exceptions.RepeatingCredentialException;
import com.shahaam.equipend.exceptions.UniqueIdentifierAlreaydExistsException;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {

    @Mock
    private UserRepository userRepo;
    @Mock
    private JwtService jwtService;
    @Mock
    private AuthenticationManager authenticationManager;
    
    @InjectMocks 
    private AuthService authService;
    
    @Mock 
    private PasswordEncoder passwordEncoder;
    
    UUID userID;
    private User user;

    @BeforeEach 
    void setup() {

        user = new User();

        userID = UUID.randomUUID();

        user.setFullName("Muhammad Shahaam Siddiqui");
        user.setUserID(userID);
        user.setEmail("muhammadgc821@gmail.com");
        user.setCountry("pakistan");
        user.setUsername("Shahaam");
        user.setCreatedAt(Instant.now());
        user.setDob(LocalDate.of(2005, 7, 6));
        user.setPasswordHash("password-hash");
    }

    @Test
    void testUpdateUsername_Success() {
        UsernameUpdateRequestDTO req = new UsernameUpdateRequestDTO(
            "Testing251126.", "itzTesterShahaam"
        );

        when(userRepo.findById(userID)).thenReturn(Optional.of(user));
        when((passwordEncoder.matches(req.password(), user.getPassword()))).thenReturn(true);

        CredentialsUpdateResponseDTO res = authService.updateUsername(userID, req, user);

        assertNotNull(res);
        assertEquals("itztestershahaam", res.username());
        assertEquals(userID, res.userID());

        verify(userRepo, times(1)).findById(userID);
    }
    @Test
    void testpdateUsername_ThrowAccessDenied() {
        UsernameUpdateRequestDTO req = new UsernameUpdateRequestDTO(
            "Testing251126.", "itzTesterShahaam"
        );

        User dummy = new User();
        dummy.setUserID(UUID.randomUUID());

        AccessDeniedException exception = assertThrows(
            AccessDeniedException.class,
            () -> authService.updateUsername(userID, req, dummy)
        );


        assertTrue(exception.getMessage().contains("Denied"));

        verify(userRepo, never()).findById(userID);
    }
    @Test
    void testUpdateUsername_ThrowBadCredentials() {
        UsernameUpdateRequestDTO req = new UsernameUpdateRequestDTO(
            "Testing251126.", "itzTesterShahaam"
        );

        when(userRepo.findById(userID)).thenReturn(Optional.of(user));
        when((passwordEncoder.matches(req.password(), user.getPassword()))).thenReturn(false);

        InvalidPasswordException exception = assertThrows(
            InvalidPasswordException.class,
            () -> authService.updateUsername(userID, req, user)
        );


        assertTrue(exception.getMessage().contains("Wrong"));

        verify(userRepo, times(1)).findById(userID);
    }
    @Test
    void testUpdateUsername_ThrowRepeatingCredentials() {
        UsernameUpdateRequestDTO req = new UsernameUpdateRequestDTO(
            "Testing251126.", "Shahaam"
        );

        when(userRepo.findById(userID)).thenReturn(Optional.of(user));
        when((passwordEncoder.matches(req.password(), user.getPassword()))).thenReturn(true);

        RepeatingCredentialException exception = assertThrows(
            RepeatingCredentialException.class,
            () -> authService.updateUsername(userID, req, user)
        );


        assertTrue(exception.getMessage().contains("Username"));

        verify(userRepo, times(1)).findById(userID);
    }
    @Test
    void testUpdateUsername_ThrowUUIDAlreadyExist() {
        UsernameUpdateRequestDTO req = new UsernameUpdateRequestDTO(
            "Testing251126.", "itzTesterShahaam"
        );

        when(userRepo.findById(userID)).thenReturn(Optional.of(user));
        when((passwordEncoder.matches(req.password(), user.getPassword()))).thenReturn(true);
        when(userRepo.existsByUsername(req.newUsername().toLowerCase())).thenReturn(true);

        UniqueIdentifierAlreaydExistsException exception = assertThrows(
            UniqueIdentifierAlreaydExistsException.class,
            () -> authService.updateUsername(userID, req, user)
        );


        assertTrue(exception.getMessage().contains("Username"));

        verify(userRepo, times(1)).findById(userID);
    }
    @Test
    void testUpdateEmail_Success() {
        EmailUpdateRequestDTO req = new EmailUpdateRequestDTO(
            "Testing251126.", "shahaam@gmail.com"
        );

        when(userRepo.findById(userID)).thenReturn(Optional.of(user));
        when((passwordEncoder.matches(req.password(), user.getPassword()))).thenReturn(true);

        CredentialsUpdateResponseDTO res = authService.updateEmail(userID, req, user);

        assertNotNull(res);
        assertEquals("shahaam@gmail.com", res.email());
        assertEquals(userID, res.userID());

        verify(userRepo, times(1)).findById(userID);
    }
    @Test
    void testpdatEmail_ThrowAccessDenied() {
        EmailUpdateRequestDTO req = new EmailUpdateRequestDTO(
            "Testing251126.", "shahaam@gmail.com"
        );

        User dummy = new User();
        dummy.setUserID(UUID.randomUUID());

        AccessDeniedException exception = assertThrows(
            AccessDeniedException.class,
            () -> authService.updateEmail(userID, req, dummy)
        );


        assertTrue(exception.getMessage().contains("Denied"));

        verify(userRepo, never()).findById(userID);
    }
    @Test
    void testUpdateEmail_ThrowBadCredentials() {
        EmailUpdateRequestDTO req = new EmailUpdateRequestDTO(
            "Testing251126.", "shahaam@gmail.com"
        );

        when(userRepo.findById(userID)).thenReturn(Optional.of(user));
        when((passwordEncoder.matches(req.password(), user.getPassword()))).thenReturn(false);

        InvalidPasswordException exception = assertThrows(
            InvalidPasswordException.class,
            () -> authService.updateEmail(userID, req, user)
        );


        assertTrue(exception.getMessage().contains("Wrong"));

        verify(userRepo, times(1)).findById(userID);
    }
    @Test
    void testUpdateEmail_ThrowRepeatingCredentials() {
        EmailUpdateRequestDTO req = new EmailUpdateRequestDTO(
            "Testing251126.", "muhammadgc821@gmail.com"
        );

        when(userRepo.findById(userID)).thenReturn(Optional.of(user));
        when((passwordEncoder.matches(req.password(), user.getPassword()))).thenReturn(true);

        RepeatingCredentialException exception = assertThrows(
            RepeatingCredentialException.class,
            () -> authService.updateEmail(userID, req, user)
        );


        assertTrue(exception.getMessage().contains("Email"));

        verify(userRepo, times(1)).findById(userID);
    }
    @Test
    void testUpdateEmail_ThrowUUIDAlreadyExist() {
        EmailUpdateRequestDTO req = new EmailUpdateRequestDTO(
            "Testing251126.", "shahaam@gmail.com"
        );

        when(userRepo.findById(userID)).thenReturn(Optional.of(user));
        when((passwordEncoder.matches(req.password(), user.getPassword()))).thenReturn(true);
        when(userRepo.existsByEmail(req.newEmail().toLowerCase())).thenReturn(true);

        UniqueIdentifierAlreaydExistsException exception = assertThrows(
            UniqueIdentifierAlreaydExistsException.class,
            () -> authService.updateEmail(userID, req, user)
        );


        assertTrue(exception.getMessage().contains("Email"));

        verify(userRepo, times(1)).findById(userID);
    }
    @Test
    void testUpdateName_Success() {
        NameUpdateRequestDTO req = new NameUpdateRequestDTO(
            "Testing251126.", "Muhammad Shahaam"
        );

        when(userRepo.findById(userID)).thenReturn(Optional.of(user));
        when((passwordEncoder.matches(req.password(), user.getPassword()))).thenReturn(true);

        CredentialsUpdateResponseDTO res = authService.updateName(userID, req, user);

        assertNotNull(res);
        assertEquals("Muhammad Shahaam", res.fullName());
        assertEquals(userID, res.userID());

        verify(userRepo, times(1)).findById(userID);
    }
    @Test
    void testpdatName_ThrowAccessDenied() {
        NameUpdateRequestDTO req = new NameUpdateRequestDTO(
            "Testing251126.", "Muhammad Shahaam"
        );


        User dummy = new User();
        dummy.setUserID(UUID.randomUUID());

        AccessDeniedException exception = assertThrows(
            AccessDeniedException.class,
            () -> authService.updateName(userID, req, dummy)
        );


        assertTrue(exception.getMessage().contains("Denied"));

        verify(userRepo, never()).findById(userID);
    }
    @Test
    void testUpdateName_ThrowBadCredentials() {
        NameUpdateRequestDTO req = new NameUpdateRequestDTO(
            "Testing251126.", "Muhammad Shahaam"
        );

        when(userRepo.findById(userID)).thenReturn(Optional.of(user));
        when((passwordEncoder.matches(req.password(), user.getPassword()))).thenReturn(false);

        InvalidPasswordException exception = assertThrows(
            InvalidPasswordException.class,
            () -> authService.updateName(userID, req, user)
        );


        assertTrue(exception.getMessage().contains("Wrong"));

        verify(userRepo, times(1)).findById(userID);
    }
    @Test
    void testUpdateName_ThrowRepeatingCredentials() {
        NameUpdateRequestDTO req = new NameUpdateRequestDTO(
            "Testing251126.", "Muhammad Shahaam Siddiqui"
        );

        when(userRepo.findById(userID)).thenReturn(Optional.of(user));
        when((passwordEncoder.matches(req.password(), user.getPassword()))).thenReturn(true);

        RepeatingCredentialException exception = assertThrows(
            RepeatingCredentialException.class,
            () -> authService.updateName(userID, req, user)
        );


        assertTrue(exception.getMessage().contains("Name"));

        verify(userRepo, times(1)).findById(userID);
    }
    @Test
    void testUpdatePassword_Success() {
        PasswordUpdateRequestDTO req = new PasswordUpdateRequestDTO(
            "Testing251126.", "Testing2222."
        );

        when(userRepo.findById(userID)).thenReturn(Optional.of(user));
        when((passwordEncoder.matches(req.currentPassword(), user.getPassword()))).thenReturn(true);
        when((passwordEncoder.matches(req.newPassword(), user.getPassword()))).thenReturn(false);
        when(passwordEncoder.encode(req.newPassword())).thenReturn("$2a$10$fakeHashForTest");
        

        CredentialsUpdateResponseDTO res = authService.updatePassword(userID, req, user);

        assertNotNull(res);
        assertEquals("shahaam", res.username());
        assertEquals(userID, res.userID());

        verify(userRepo, times(1)).findById(userID);
    }
    @Test
    void testpdatPassword_ThrowAccessDenied() {
        PasswordUpdateRequestDTO req = new PasswordUpdateRequestDTO(
            "Testing251126.", "Testing2222."
        );

        User dummy = new User();
        dummy.setUserID(UUID.randomUUID());

        AccessDeniedException exception = assertThrows(
            AccessDeniedException.class,
            () -> authService.updatePassword(userID, req, dummy)
        );


        assertTrue(exception.getMessage().contains("Denied"));

        verify(userRepo, never()).findById(userID);
    }
    @Test
    void testUpdatePassword_ThrowBadCredentials() {
        PasswordUpdateRequestDTO req = new PasswordUpdateRequestDTO(
            "Testing251126.", "Testing22222."
        );

        when(userRepo.findById(userID)).thenReturn(Optional.of(user));
        when((passwordEncoder.matches(req.currentPassword(), user.getPassword()))).thenReturn(false);


        InvalidPasswordException exception = assertThrows(
            InvalidPasswordException.class,
            () -> authService.updatePassword(userID, req, user)
        );


        assertTrue(exception.getMessage().contains("Wrong"));

        verify(userRepo, times(1)).findById(userID);
    }
    @Test
    void testUpdatePassword_ThrowRepeatingCredentials() {
        PasswordUpdateRequestDTO req = new PasswordUpdateRequestDTO(
            "Testing251126.", "Testing22222."
        );

        when(userRepo.findById(userID)).thenReturn(Optional.of(user));
        when((passwordEncoder.matches(req.currentPassword(), user.getPassword()))).thenReturn(true);
         when((passwordEncoder.matches(req.newPassword(), user.getPassword()))).thenReturn(true);


        RepeatingCredentialException exception = assertThrows(
            RepeatingCredentialException.class,
            () -> authService.updatePassword(userID, req, user)
        );


        assertTrue(exception.getMessage().contains("Password"));

        verify(userRepo, times(1)).findById(userID);
    }
}