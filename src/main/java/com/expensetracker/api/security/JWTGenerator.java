package com.expensetracker.api.security;

import com.expensetracker.api.models.UserEntity;
import com.expensetracker.api.repositories.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;

@Component
public class JWTGenerator {

    private final UserRepository userRepo;

    @Autowired
    public JWTGenerator(UserRepository userRepo) {
        this.userRepo = userRepo;
    }

    public String generateToken(Authentication authentication) {

        /* 1️⃣  Collect Spring-Security roles from the principal */
//        org.springframework.security.core.userdetails.User springUser =
//                (org.springframework.security.core.userdetails.User) authentication.getPrincipal();
        CustomUserDetails springUser =
                (CustomUserDetails) authentication.getPrincipal();

        List<String> roles = springUser.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();                         // e.g. ROLE_ADMIN

        /* 2️⃣  Load the actual entity to fetch its numeric id */
        String username = authentication.getName();                       // same as springUser.getUsername()
        UserEntity entity = userRepo.findByUsername(username)
                .orElseThrow();                       // handle properly in prod

        int userId = entity.getId();                                      // <-- the value we will embed

        /* 3️⃣  Standard JWT boilerplate */
        Date now        = new Date();
        Date expiryDate = new Date(now.getTime() + SecurityConstants.JWT_EXPIRATION);

        return Jwts.builder()
                .setSubject(username)          // "sub": username / email
                .claim("id", userId)           // NEW: numeric user id
                .claim("roles", roles)         // existing roles claim
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS512, SecurityConstants.JWT_SECRET)
                .compact();
    }

    public String getUsernameFromJWT(String token) {
        Claims claims = Jwts.parser()
                .setSigningKey(SecurityConstants.JWT_SECRET)
                .build()
                .parseClaimsJws(token)
                .getBody();
        return claims.getSubject();
    }

    public boolean validateToken(String token) {
        try {
            Jwts.parser()
                    .setSigningKey(SecurityConstants.JWT_SECRET)
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (Exception ex) {
            throw new AuthenticationCredentialsNotFoundException(
                    "JWT was expired or incorrect", ex.fillInStackTrace());
        }
    }
}
