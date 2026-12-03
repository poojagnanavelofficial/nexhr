package com.nexhr.security;
import com.nexhr.entity.Account;
import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class Tokens {
    private final SecretKey key;
    private final long ttl;
    public Tokens(@Value("${app.jwt.secret}") String secret, @Value("${app.jwt.expiration-ms}") long ttl) {
        this.key=Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.ttl=ttl;
    }
    public String issue(Account a) {
        Instant now=Instant.now();
        return Jwts.builder().subject(a.id.toString()).issuer("nexhr")
            .claim("version",a.sessionVersion).issuedAt(Date.from(now))
            .expiration(Date.from(now.plusMillis(ttl))).signWith(key).compact();
    }
    public Claims verify(String token) {
        return Jwts.parser().verifyWith(key).requireIssuer("nexhr").build()
            .parseSignedClaims(token).getPayload();
    }
}
