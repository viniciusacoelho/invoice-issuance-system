package br.com.viniciusacoelho.invoice_issuance_system.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;

import java.util.List;

public class JwtCreator {

    protected static final String HEADER_AUTHORIZATION = "Authorization";

    private static final String ROLE_AUTHORITIES = "authorities";

    public static String create(String prefix, String key, JwtObject jwtObject) {
        String token = Jwts.builder()
                .subject(jwtObject.getSubject())
                .issuedAt(jwtObject.getIssuedAt())
                .expiration(jwtObject.getExpiration())
                .claim(ROLE_AUTHORITIES, checkRoles(jwtObject.getRoles()))
                .signWith(secretKey(key), Jwts.SIG.HS512)
                .compact();
        return prefix + " " + token;
    }

    @SuppressWarnings("unchecked")
    public static JwtObject create(String token, String prefix, String key) {
        Claims claims = getClaims(token.replace(prefix + " ", ""), key);
        return JwtObject.builder()
                .subject(claims.getSubject())
                .expiration(claims.getExpiration())
                .issuedAt(claims.getIssuedAt())
                .roles(claims.get(ROLE_AUTHORITIES, List.class))
                .build();
    }

    private static Claims getClaims(String token, String key) {
        return Jwts.parser()
                .verifyWith(secretKey(key))
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    private static SecretKey secretKey(String key) {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(key));
    }

    private static List<String> checkRoles(List<String> roles) {
        return roles.stream()
                .map(role -> "ROLE_".concat(role.replace("ROLE_", "")))
                .toList();
    }

}
