package com.example.logisticssystem.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity // 开启方法级别的权限注解, 如 @PreAuthorize
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // 关闭CSRF，因为我们使用JWT
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // 无状态会话
                .authorizeHttpRequests(auth -> auth
                        // 1. 公共路径：认证相关接口允许所有用户访问
                        .requestMatchers("/api/auth/**").permitAll()

                        // 2. 快递管理 (Couriers)
                        // GET请求相对安全，可以放在一起
                        .requestMatchers(HttpMethod.GET, "/api/couriers/**").hasAnyRole("USER", "ADMIN", "EMPLOYEE")
                        // POST请求，用户和管理员可以创建
                        .requestMatchers(HttpMethod.POST, "/api/couriers", "/api/couriers/parse-from-text").hasAnyRole("USER", "ADMIN")
                        // PUT/DELETE请求危险，仅限管理员
                        .requestMatchers(HttpMethod.PUT, "/api/couriers/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/couriers/**").hasRole("ADMIN")

                        // --- 3. 地址管理 (Addresses) ---
                        // 用户可以对自己的地址簿进行完整的增删改查
                        .requestMatchers("/api/addresses/**").hasAnyRole("USER", "ADMIN")

                        // 4. 智能问答 (QA)
                        .requestMatchers("/api/qa/**").hasAnyRole("USER", "ADMIN", "EMPLOYEE")

                        // (未来可能添加的模块)
                        // 5. 通知公告 (Notifications)
                        // 所有登录用户都可以查看
                        // .requestMatchers(HttpMethod.GET, "/api/notifications/**").authenticated()
                        // 只有管理员可以发布和修改
                        // .requestMatchers("/api/notifications/**").hasRole("ADMIN")

                        // 6. 员工和分配管理 (Employees & Assignments) - 仅限管理员
                        // .requestMatchers("/api/employees/**").hasRole("ADMIN")
                        // .requestMatchers("/api/assignments/**").hasRole("ADMIN")

                        // 7. 其他所有请求都需要认证
                        .anyRequest().authenticated()
                );

        // 在UsernamePasswordAuthenticationFilter之前添加我们自定义的JWT过滤器
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}