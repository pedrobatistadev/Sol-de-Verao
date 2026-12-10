package com.projeto.sol_de_verao.controllers.docs;

import com.projeto.sol_de_verao.dto.security.AccountCredentialsDTO;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.http.ResponseEntity;

public interface AuthControllerDocs {
    @Operation(summary = "Authenticates an user and returns a token", description = "Authenticates an user and returns a token", tags = {"JSON Web Token"})
    ResponseEntity<?> signin(AccountCredentialsDTO credentials);

    @Operation(summary = "Refresh token for authenticated user and returns a token", description = "Refresh token for authenticated user and returns a token", tags = {"JSON Web Token"})
    ResponseEntity<?> refreshToken(String username, String refreshToken);
}
