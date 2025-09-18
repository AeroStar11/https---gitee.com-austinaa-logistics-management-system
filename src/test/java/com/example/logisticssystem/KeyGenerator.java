package com.example.logisticssystem;

import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.util.Base64;
import javax.crypto.SecretKey;

public class KeyGenerator {
    public static void main(String[] args) {
        // 为 HS512 算法生成一个安全的密钥
        SecretKey key = Keys.secretKeyFor(SignatureAlgorithm.HS512);

        // 将密钥的字节数组进行 Base64 编码
        String base64Key = Base64.getEncoder().encodeToString(key.getEncoded());

        System.out.println("Generated Base64 Key for HS512: ");
        System.out.println(base64Key);
    }
}