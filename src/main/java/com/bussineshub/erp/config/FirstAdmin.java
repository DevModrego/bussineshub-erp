package com.bussineshub.erp.config;

import com.bussineshub.erp.dto.RegisterRequest;
import com.bussineshub.erp.model.User;
import com.bussineshub.erp.repository.UserRepository;
import com.bussineshub.erp.service.AuthService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FirstAdmin {
    @Bean
    CommandLineRunner initializeAdmin(UserRepository users, AuthService auth) {
        return args -> {
            String password = System.getenv("ERP_INITIAL_PASSWORD");
            if (password == null || users.count() != 0) return;
            if (password.isBlank() || password.length() < 12) {
                throw new IllegalArgumentException("La contraseña inicial requiere 12 caracteres como mínimo");
            }
            RegisterRequest request = new RegisterRequest();
            request.setUsername("admin");
            request.setFullName("Administrador");
            request.setEmail("admin@example.com");
            request.setPassword(password);
            request.setRole(User.Role.ADMIN);
            auth.register(request);
        };
    }
}
