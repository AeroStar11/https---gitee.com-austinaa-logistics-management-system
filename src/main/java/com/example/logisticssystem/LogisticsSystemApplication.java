package com.example.logisticssystem;

import com.example.logisticssystem.entity.User;
import com.example.logisticssystem.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class LogisticsSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(LogisticsSystemApplication.class, args);
    }

    @Bean
    CommandLineRunner createInitialUsers(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin123"))
                        .roles("ROLE_USER") // ✅ 以字符串形式存储角色
                        .build();
                userRepository.save(admin);
                System.out.println(">>> Created admin user: admin/admin123");
            }
        };
    }
}
