
package com.example.financialtracker.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;

@Component
public class JwtUtil {

    // 🔑 Secret key minimal 32 karakter untuk HS256
    private final SecretKey SECRET_KEY = Keys.hmacShaKeyFor(
            "iniRahasiaSuperAmanBangetDanPanjangMinimal32Karakter!".getBytes()
    );

    // 🏷️ Generate token berdasarkan username
    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username) // simpan username di dalam token
                .setIssuedAt(new Date()) // waktu token dibuat
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60)) // token berlaku 1 jam
                .signWith(SECRET_KEY, SignatureAlgorithm.HS256) // algoritma HS256
                .compact();
    }

    // 🔎 Ambil username dari token
    public String extractUsername(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    // ⏳ Cek apakah token sudah expired
    private boolean isTokenExpired(String token) {
        Date expiration = Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getExpiration();
        return expiration.before(new Date());
    }

    // ✅ Validasi token dengan username
    public boolean validateToken(String token, String username) {
        return username.equals(extractUsername(token)) && !isTokenExpired(token);
    }
}
