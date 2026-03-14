package com.example.rfid_backend.config;

import java.util.Arrays;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.rfid_backend.repository.RoleRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j; 

@Component
@RequiredArgsConstructor
@Slf4j 
public class LiquibaseRoleLogger implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) throws Exception {
        log.info("--- Проверка статуса создания начальных ролей Liquibase ---"); 

        Arrays.stream(AppRoles.values()).forEach(appRole -> {
            roleRepository.findByRoleName(appRole.name())
                    .ifPresentOrElse(
                            role -> log.info("Роль '{}' найдена в базе данных. Liquibase успешно вставил ее.", appRole.name()),
                            () -> log.warn("Роль '{}' НЕ найдена в базе данных. Возможно, Liquibase не смог ее вставить или она была удалена.", appRole.name())
                    );
        });

        log.info("--- Проверка создания начальных ролей Liquibase завершена ---");
    }
}
