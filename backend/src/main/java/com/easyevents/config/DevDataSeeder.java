package com.easyevents.config;

import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.easyevents.event.CalendarEvent;
import com.easyevents.event.CalendarEventRepository;
import com.easyevents.user.AppUser;
import com.easyevents.user.AppUserRepository;

/** Dev only: recreates the "admin admin Admin" user from the old users.txt. */
@Configuration
@Profile("dev")
public class DevDataSeeder {

    @Bean
    CommandLineRunner seed(AppUserRepository users, CalendarEventRepository events, PasswordEncoder encoder) {
        return args -> {
            if (users.existsByUsername("admin")) {
                return;
            }
            AppUser admin = users.save(new AppUser("admin", encoder.encode("admin"), "Admin", "admin@example.com"));
            events.save(new CalendarEvent(admin, LocalDate.now(), LocalTime.of(9, 30), "Try out Easy Events", "Seeded in dev"));
        };
    }
}
