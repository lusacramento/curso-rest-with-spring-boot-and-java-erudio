package br.com.erudio.services;

import br.com.erudio.data.dto.security.AccountCredentialsDTO;
import br.com.erudio.data.dto.security.TokenDTO;
import br.com.erudio.exception.RequiredObjectIsNullException;
import br.com.erudio.model.User;
import br.com.erudio.repository.PermissionRepository;
import br.com.erudio.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.stereotype.Service;
import br.com.erudio.security.jwt.JwtTokenProvider;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    Logger logger = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private UserRepository repository;

    @Autowired
    private PermissionRepository permissionRepository;

    public ResponseEntity<TokenDTO> signIn(AccountCredentialsDTO credentials) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        credentials.getUsername(),
                        credentials.getPassword()));

        var user = repository.findByUsername(credentials.getUsername());
        if (user == null)
            throw new UsernameNotFoundException("Username " + credentials.getUsername() + "not found!");

        var token = tokenProvider.createAccessToken(
                user.getId(),
                credentials.getUsername(),
                user.getRoles());
        token.setRoles(user.getRoles());
        return ResponseEntity.ok(token);
    }

    public ResponseEntity<TokenDTO> refreshToken(String username, String refreshToken) throws Exception {
        var user = repository.findByUsername(username);
        TokenDTO token;

        if (user != null) {
            token = tokenProvider.refreshToken(refreshToken);
            token.setRoles(user.getRoles());
        } else {
            throw new UsernameNotFoundException("Username " + username + "not found!");
        }
        return ResponseEntity.ok(token);
    }

    public AccountCredentialsDTO create(AccountCredentialsDTO user) {
        if (user == null)
            throw new RequiredObjectIsNullException();

        logger.info("Creating one new User...");
        var entity = setNewUser(user);

        var dto = repository.save(entity);

        return new AccountCredentialsDTO(dto.getUsername(), null, dto.getFullName());
    }

    private User setNewUser(AccountCredentialsDTO user) {
        User entity = new User();
        entity.setFullName(user.getFullname());
        entity.setUsername(user.getUsername());
        entity.setPassword(generateHashedPassword(user.getPassword()));
        entity.setAccountNonExpired(true);
        entity.setAccountNonLocked(true);
        entity.setCredentialsNonExpired(true);
        entity.setEnabled(true);

        // Assign MANAGER role by default
        var managerRole = permissionRepository.findByDescription("MANAGER");
        if (managerRole != null) {
            entity.getPermissions().add(managerRole);
        }

        return entity;
    }

    private String generateHashedPassword(String password) {
        PasswordEncoder pbkdf2Encoder = new Pbkdf2PasswordEncoder(
                "",
                8,
                185000,
                Pbkdf2PasswordEncoder.SecretKeyFactoryAlgorithm.PBKDF2WithHmacSHA256);

        Map<String, PasswordEncoder> encoders = new HashMap<>();
        encoders.put("pbkdf2", pbkdf2Encoder);
        DelegatingPasswordEncoder passwordEncoder = new DelegatingPasswordEncoder("pbkdf2", encoders);

        passwordEncoder.setDefaultPasswordEncoderForMatches(pbkdf2Encoder);
        return passwordEncoder.encode(password);

    }
}
