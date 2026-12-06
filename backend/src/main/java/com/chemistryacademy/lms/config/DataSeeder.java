
package com.chemistryacademy.lms.config;

import com.chemistryacademy.lms.model.*;
import com.chemistryacademy.lms.repo.*;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seed(
            CourseRepository courses,
            PracticalRepository practicals,
            UserRepository users,
            PasswordEncoder encoder,

            @Value("${app.admin.email:}") String adminEmail,
            @Value("${app.admin.password:}") String adminPassword) {

        return args -> {

            // Create admin only when credentials are configured
            if (adminEmail != null && !adminEmail.isBlank()
                    && adminPassword != null && !adminPassword.isBlank()) {

                AppUser admin = users.findByEmail(adminEmail)
                        .orElseGet(() -> {
                            AppUser created = new AppUser();
                            created.setFullName("A2Z Practical Admin");
                            created.setEmail(adminEmail);
                            created.setPassword(encoder.encode(adminPassword));
                            created.setRole(Role.ADMIN);
                            return created;
                        });

                admin.setEmailVerified(true);
                users.save(admin);
            }

            // Create courses for all boards
            for (Board board : Board.values()) {

                Course course = courses.findByBoard(board)
                        .orElseGet(() -> courses.save(
                                new Course(
                                        board,
                                        board + " Chemistry Practical Course",
                                        new BigDecimal("149.00")
                                )
                        ));

                course.setPrice(new BigDecimal("149.00"));
                courses.save(course);

                // Create practicals if none exist
                if (practicals.findByCourseIdOrderByPracticalNumber(
                        course.getId()).isEmpty()) {

                    String[] topics = {
                            "Volumetric Analysis",
                            "Qualitative Analysis",
                            "Salt Analysis",
                            "Chemical Kinetics",
                            "Preparation and Properties"
                    };

                    for (int i = 1; i <= 149; i++) {

                        Practical p = new Practical();

                        p.setCourse(course);
                        p.setPracticalNumber(i);
                        p.setTitle("Chemistry Practical "
                                + String.format("%03d", i));

                        p.setTopic(topics[(i - 1) % topics.length]);

                        p.setAim("Add the verified experiment aim here.");
                        p.setProcedureText(
                                "Add the complete experiment procedure here.");
                        p.setObservations(
                                "Add observation table and calculations here.");
                        p.setResult("Add the expected result here.");
                        p.setPrecautions(
                                "Add experiment-specific precautions here.");

                        p.setPublished(false);

                        practicals.save(p);
                    }
                }
            }
        };
    }
}
