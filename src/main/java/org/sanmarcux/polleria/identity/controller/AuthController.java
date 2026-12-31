package org.sanmarcux.polleria.identity.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.util.stream.Stream;
import org.sanmarcux.polleria.identity.dto.CurrentSession;
import org.sanmarcux.polleria.identity.model.RoleName;
import org.sanmarcux.polleria.identity.service.AccountService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Login and logout are Spring Security filters; see SecurityConfig. */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication")
class AuthController {

    private final AccountService accounts;

    AuthController(AccountService accounts) {
        this.accounts = accounts;
    }

    @GetMapping("/session")
    @Operation(summary = "Who is signed in", description = "Public. Tells the pages what to show.")
    CurrentSession session(HttpServletRequest request) {
        return Stream.of(RoleName.values())
                .filter(role -> request.isUserInRole(role.name()))
                .findFirst()
                .map(role -> new CurrentSession(role, accounts.emailOf(Long.parseLong(request.getRemoteUser()))))
                .orElse(new CurrentSession(null, null));
    }
}
