package com.eventmanager.backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/** Tạo và kiểm tra JWT: subject = tên đăng nhập, claim "vaiTro". */
@Service
public class JwtService {

    private static final long THOI_HAN_MS = 8L * 60 * 60 * 1000; // 8 giờ

    private final SecretKey key;

    public JwtService(@Value("${jwt.secret:}") String secret) {
        if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
            // Không cấu hình khóa -> sinh khóa ngẫu nhiên (token cũ hết hiệu lực khi khởi động lại)
            this.key = Keys.secretKeyFor(SignatureAlgorithm.HS256);
        } else {
            this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        }
    }

    public String taoToken(String tenDangNhap, String vaiTro) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(tenDangNhap)
                .claim("vaiTro", vaiTro)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + THOI_HAN_MS))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /** Claims nếu token hợp lệ, null nếu sai chữ ký / hết hạn / hỏng. */
    public Claims docToken(String token) {
        try {
            return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody();
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }
}
