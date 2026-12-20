
package com.example.apitaller.services;

import io.jsonwebtoken.Jwts;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;

@Service
public class JwtService {

    private final SecretKey secretKey;

    // Constructor: genera una clave secreta segura de 256 bits
    public JwtService() {
        this.secretKey = Jwts.SIG.HS256.key().build();
    }

    // Genera un token JWT para un usuario autenticado
    public String generateToken(Authentication authentication) {

        // Obtener los roles del usuario
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .toList();

        // Construir el token JWT
        return Jwts.builder()
                .subject(authentication.getName())
                .issuer("gestion-centro-api")
                .issuedAt(new Date())
                .expiration(new Date(
                        System.currentTimeMillis() + 86400000
                ))
                .claim("roles", roles)
                .signWith(secretKey)
                .compact();
    }

    // Devuelve la clave secreta
    public SecretKey getSecretKey() {
        return secretKey;
    }
}
