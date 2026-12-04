package mg.hei.prog3.agrifed.controller;

import mg.hei.prog3.agrifed.dto.LoginRest;
import mg.hei.prog3.agrifed.dto.TokenRest;
import mg.hei.prog3.agrifed.dto.UserRest;
import mg.hei.prog3.agrifed.exception.BadRequestException;
import mg.hei.prog3.agrifed.model.AppUser;
import mg.hei.prog3.agrifed.security.TokenService;
import mg.hei.prog3.agrifed.service.AuthService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final TokenService tokenService;

    public AuthController(AuthService authService, TokenService tokenService) {
        this.authService = authService;
        this.tokenService = tokenService;
    }

    @PostMapping("/login")
    public TokenRest login(@RequestBody LoginRest body) {
        if (body == null || isBlank(body.username()) || isBlank(body.password())) {
            throw new BadRequestException("Les champs username et password sont obligatoires.");
        }
        AppUser user = authService.authenticate(body.username().trim(), body.password());
        TokenService.IssuedToken token = tokenService.issue(user);
        return new TokenRest(token.value(), "Bearer", token.expiresInSeconds(), token.expiresAt(),
                new UserRest(user.username(), user.role().name()));
    }

    @GetMapping("/me")
    public UserRest me(@AuthenticationPrincipal Jwt jwt) {
        return new UserRest(jwt.getSubject(), jwt.getClaimAsString(TokenService.ROLE_CLAIM));
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
