package com.projeto.sol_de_verao.services;

import com.projeto.sol_de_verao.dto.security.AccountCredentialsCreateDTO;
import com.projeto.sol_de_verao.dto.security.AccountCredentialsDTO;
import com.projeto.sol_de_verao.dto.security.TokenDTO;
import com.projeto.sol_de_verao.exception.RequiredObjectNullException;
import com.projeto.sol_de_verao.model.User;
import com.projeto.sol_de_verao.repository.EmployeeRepository;
import com.projeto.sol_de_verao.repository.PermissionRepository;
import com.projeto.sol_de_verao.repository.UserRepository;
import com.projeto.sol_de_verao.security.jwt.JwtTokenProvider;
import jakarta.persistence.EntityNotFoundException;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.projeto.sol_de_verao.mapper.ObjectMapper.parseObject;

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
    private EmployeeRepository employeeRepository;

    @Autowired
    private PermissionRepository permissionRepository;

    public ResponseEntity<TokenDTO> signIn(AccountCredentialsDTO credentials) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        credentials.getUsername(),
                        credentials.getPassword()));

        var user = repository.findByUserName(credentials.getUsername());
        if (user == null) {
            throw new UsernameNotFoundException("Username " + credentials.getUsername() + " not found");
        }

        var token = tokenProvider.createAccessToken(
                credentials.getUsername(),
                user.getRoles()
        );

        return ResponseEntity.ok(token);
    }

    public ResponseEntity<TokenDTO> refreshToken(String username, String refreshToken) {
        var user = repository.findByUserName(username);
        TokenDTO token;
        if (user != null) {
            token = tokenProvider.refreshToken(refreshToken);
        } else {
            throw new UsernameNotFoundException("Username " + username + " not found");
        }

        return ResponseEntity.ok(token);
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

    public AccountCredentialsDTO create(AccountCredentialsCreateDTO user) {
        if (user == null) {
            throw new RequiredObjectNullException();
        }
        logger.warn("Creating one new User!");

        var entity = new User();

        var employee = employeeRepository.findById(user.getEmployee()).orElseThrow(() -> new EntityNotFoundException("ID field not found"));

        entity.setEmployee(employee);
        entity.setUserName(user.getUsername());
        entity.setPassword(generateHashedPassword(user.getPassword()));
        entity.setAccountNonExpired(true);
        entity.setAccountNonLocked(true);
        entity.setCredentialsNonExpired(true);

        var admin = permissionRepository.findByName("ADMIN");
        var user1 = permissionRepository.findByName("USER");

        entity.setPermissions(List.of(admin,user1));
        entity.setEnabled(true);

        var save = repository.save(entity);

        return new AccountCredentialsDTO(save.getUsername(),save.getPassword());
    }
}
