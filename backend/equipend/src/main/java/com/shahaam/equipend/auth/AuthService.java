package com.shahaam.equipend.auth;

import java.util.List;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shahaam.equipend.config.JwtService;
import com.shahaam.equipend.exceptions.InvalidPasswordException;
import com.shahaam.equipend.exceptions.RecordNotFoundException;
import com.shahaam.equipend.exceptions.RepeatingCredentialException;
import com.shahaam.equipend.exceptions.UniqueIdentifierAlreaydExistsException;
import com.shahaam.equipend.exceptions.UserNotFoundException;
import com.shahaam.equipend.utils.ValidationsMethods;

import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class AuthService {
    private static final int MIN_SEARCH_LENGTH = 2;

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authManager;

    @Transactional
    public AuthenticationResponseDTO register(RegisterRequestDTO req) {

        User user = mapFromRegisterRequestDTO(req);

        if (userRepo.existsByEmail(user.getEmail()))
            throw new UniqueIdentifierAlreaydExistsException("Email");

        if (userRepo.existsByUsername(user.getUsername()))
            throw new UniqueIdentifierAlreaydExistsException("Username");

        try {
            userRepo.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            throw new UniqueIdentifierAlreaydExistsException("Username or email");
        }

        String jwtToken = jwtService.generateToken(user.getUserID());

        return new AuthenticationResponseDTO(
            user.getUserID(), user.getUsername(),
            user.getFullName(), user.getEmail(),
            jwtToken
        );
    }

    @Transactional(readOnly = true)
    public AuthenticationResponseDTO authenticate(AuthenticateRequestDTO req) {

        Authentication authentication = authManager.authenticate(new UsernamePasswordAuthenticationToken(
            req.identifier(), req.password()
        ));

        User user = (User) authentication.getPrincipal();

        String jwtToken = jwtService.generateToken(user.getUserID());

        return new AuthenticationResponseDTO(
            user.getUserID(), user.getUsername(), user.getFullName(),
            user.getEmail(), jwtToken
        );
    }
    @Transactional(readOnly = true)
    public List<SearchResultsDTO> lookUpSearch(String query) {

        if (query == null || query.trim().length() < MIN_SEARCH_LENGTH)
            return List.of();

        String cleaned = query.trim();

        List<User> searchResults = userRepo.findTop20ByUsernameStartingWithOrFullNameContainingIgnoreCase(
            cleaned.toLowerCase(), cleaned
        );

        return searchResults.stream().map(this::mapToSearchResultsDTO).toList();
    }

    @Transactional(readOnly = false)
    public SearchResultsDTO searchById(UUID id) {
        ValidationsMethods.checkNullObject(id, "User ID");
        
        return mapToSearchResultsDTO(userRepo.findById(id).orElseThrow(
            () -> new RecordNotFoundException("User", id.toString())
        ));
    }

    @Transactional 
    public CredentialsUpdateResponseDTO updateUsername(
        UUID id,
        UsernameUpdateRequestDTO req,
        User loggedInUser
    ) {
        ValidationsMethods.checkNullObject(id, "User ID");
        if (loggedInUser == null || !loggedInUser.getUserID().equals(id))
            throw new AccessDeniedException("Access Denied to User");

        User user = userRepo.findById(id).orElseThrow(() -> new UserNotFoundException());

        if (!passwordEncoder.matches(req.password(), user.getPassword()))
            throw new InvalidPasswordException("Wrong Password");

        if (user.getUsername().equals(req.newUsername().toLowerCase()))
            throw new RepeatingCredentialException("Username");
        
        if (userRepo.existsByUsername(req.newUsername().toLowerCase()))
            throw new UniqueIdentifierAlreaydExistsException("Username");

        user.setUsername(req.newUsername());

        return new CredentialsUpdateResponseDTO(
            user.getUserID(), user.getUsername(), user.getFullName(), user.getEmail());
    }
    @Transactional 
    public CredentialsUpdateResponseDTO updateName(
        UUID id,
        NameUpdateRequestDTO req,
        User loggedInUser
    ) {
        ValidationsMethods.checkNullObject(id, "User ID");
        if (loggedInUser == null || !loggedInUser.getUserID().equals(id))
            throw new AccessDeniedException("Access Denied to User");

        User user = userRepo.findById(id).orElseThrow(() -> new UserNotFoundException());

        if (!passwordEncoder.matches(req.password(), user.getPassword()))
            throw new InvalidPasswordException("Wrong Password");

        if (user.getFullName().equals(req.newFullName()))
            throw new RepeatingCredentialException("Name ");

        user.setFullName(req.newFullName());

        return new CredentialsUpdateResponseDTO(
            user.getUserID(), user.getUsername(), user.getFullName(), user.getEmail());
    }
    @Transactional 
    public CredentialsUpdateResponseDTO updateEmail(
        UUID id,
        EmailUpdateRequestDTO req,
        User loggedInUser
    ) {
        ValidationsMethods.checkNullObject(id, "User ID");
        if (loggedInUser == null || !loggedInUser.getUserID().equals(id))
            throw new AccessDeniedException("Access Denied to User");

        User user = userRepo.findById(id).orElseThrow(() -> new UserNotFoundException());

        if (!passwordEncoder.matches(req.password(), user.getPassword()))
            throw new InvalidPasswordException("Wrong Password");

        if (user.getEmail().equals(req.newEmail().toLowerCase()))
            throw new RepeatingCredentialException("Email ");

        if (userRepo.existsByEmail(req.newEmail().toLowerCase()))
            throw new UniqueIdentifierAlreaydExistsException("Email ");

        user.setEmail(req.newEmail());

        return new CredentialsUpdateResponseDTO(
            user.getUserID(), user.getUsername(), user.getFullName(), user.getEmail());
    }
    @Transactional
    public CredentialsUpdateResponseDTO updatePassword(
        UUID id,
        PasswordUpdateRequestDTO req,
        User loggedInUser
    ) {
        ValidationsMethods.checkNullObject(id, "User ID");
        if (loggedInUser == null || !loggedInUser.getUserID().equals(id))
            throw new AccessDeniedException("Access Denied to User");

        User user = userRepo.findById(id).orElseThrow(() -> new UserNotFoundException());

        if (!passwordEncoder.matches(req.currentPassword(), user.getPassword()))
            throw new InvalidPasswordException("Wrong Current Password");

        if (passwordEncoder.matches(req.newPassword(), user.getPassword()))
            throw new RepeatingCredentialException("Password");

        ValidationsMethods.validatePassword(req.newPassword());

        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));

        return new CredentialsUpdateResponseDTO(
            user.getUserID(), user.getUsername(), user.getFullName(), user.getEmail());
    }

    protected User mapFromRegisterRequestDTO(RegisterRequestDTO req) {
        ValidationsMethods.validatePassword(req.password());
        return new User(
            req.fullName(), clean(req.username()), clean(req.email()),
            passwordEncoder.encode(req.password()), req.dob(), req.country()
        );
    }
    protected SearchResultsDTO mapToSearchResultsDTO(User user) {
        return new SearchResultsDTO(user.getUserID(), user.getUsername(), user.getFullName());
    }
    private String clean(String value) {
        return (value == null) ? null : value.trim();
    }
}