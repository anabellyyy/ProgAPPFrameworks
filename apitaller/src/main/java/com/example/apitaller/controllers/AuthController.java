
package com.example.apitaller.controllers;

import com.example.apitaller.entities.Usuario;
import com.example.apitaller.dto.LoginRequest;
import com.example.apitaller.dto.RegisterRequest;
import com.example.apitaller.repositories.UsuarioRepository;
import com.example.apitaller.services.JwtService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {

        try {
            Authentication authentication =
                    authenticationManager.authenticate(
                            new UsernamePasswordAuthenticationToken(
                                    loginRequest.email(),
                                    loginRequest.password()
                            )
                    );

            String token = jwtService.generateToken(authentication);

            return ResponseEntity.ok(Map.of("token", token));

        } catch (AuthenticationException e) {

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Credenciales incorrectas"));
        }
    }

    // REGISTRO
    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterRequest registerRequest) {

        // Comprobar si el email ya existe
        if (usuarioRepository.existsByEmail(registerRequest.email())) {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "El email ya está registrado"));
        }

        // Comprobar que las contraseñas coinciden
        if (!registerRequest.password().equals(registerRequest.password2())) {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Las dos contraseñas no coinciden"));
        }

        // Crear usuario
        Usuario usuario = new Usuario();
        usuario.setEmail(registerRequest.email());
        usuario.setUsername(registerRequest.email());
        usuario.setEmail(registerRequest.email());

        // Cifrar la contraseña
        usuario.setPassword(
                passwordEncoder.encode(registerRequest.password())
        );

        // Asignar rol por defecto
        usuario.setRoles("ROLE_USER");

        usuario.setEnabled(true);

        // Guardar usuario en la base de datos
        usuarioRepository.save(usuario);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Usuario registrado correctamente"));

    }
}
