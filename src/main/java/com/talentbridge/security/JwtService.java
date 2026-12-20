package com.talentbridge.security;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import com.talentbridge.entity.Appartenance;
import com.talentbridge.entity.Utilisateur;

@Service
public class JwtService {

    private final JwtEncoder jwtEncoder;

    public JwtService(JwtEncoder jwtEncoder) {
        this.jwtEncoder = jwtEncoder;
    }

    public String generateToken(Utilisateur utilisateur, Appartenance appartenance) {

        Instant now = Instant.now();

        String role = "ROLE_" + appartenance.getRole().getNomRole();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("talentbridge")
                .issuedAt(now)
                .expiresAt(now.plus(24, ChronoUnit.HOURS))
                .subject(utilisateur.getEmail())
                .claim("userId", utilisateur.getId())
                .claim("organizationId", appartenance.getOrganisation().getId())
                .claim("roles", role)
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}