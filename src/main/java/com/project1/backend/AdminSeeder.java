package com.project1.backend;

import com.project1.backend.User.*;
import com.project1.backend.User.dto.CreateUserRequest;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Builder
public class AdminSeeder implements ApplicationListener<ContextRefreshedEvent> {
    private final UserRepository userRepository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        this.createOwnerAdminstrator();
    }

    private void createOwnerAdminstrator(){

        if(!userRepository.findAll().isEmpty()){
            return;
        }

        Users user = Users.builder()
                .firstName("test")
                .middleName("test")
                .lastName("test")
                .email("admin@gmail.com")
                .password(encoder.encode("admin123"))
                .role(Role.ADMIN)
                .build();

        userRepository.save(user);
    }
}
