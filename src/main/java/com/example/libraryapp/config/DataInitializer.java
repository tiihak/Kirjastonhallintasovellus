package com.example.libraryapp.config;

import com.example.libraryapp.entity.Book;
import com.example.libraryapp.entity.Category;
import com.example.libraryapp.entity.Role;
import com.example.libraryapp.entity.User;
import com.example.libraryapp.repository.BookRepository;
import com.example.libraryapp.repository.CategoryRepository;
import com.example.libraryapp.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            BookRepository bookRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User();
                admin.setUsername("admin");
                admin.setEmail("admin@example.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole(Role.ADMIN);
                userRepository.save(admin);
            }

            if (userRepository.findByUsername("super").isEmpty()) {
                User superUser = new User();
                superUser.setUsername("super");
                superUser.setEmail("super@example.com");
                superUser.setPassword(passwordEncoder.encode("super123"));
                superUser.setRole(Role.SUPER);
                userRepository.save(superUser);
            }

            if (userRepository.findByUsername("user").isEmpty()) {
                User user = new User();
                user.setUsername("user");
                user.setEmail("user@example.com");
                user.setPassword(passwordEncoder.encode("user123"));
                user.setRole(Role.USER);
                userRepository.save(user);
            }

            Category fantasy = categoryRepository.findAll().stream()
                    .filter(c -> "Fantasia".equals(c.getName()))
                    .findFirst()
                    .orElseGet(() -> {
                        Category c = new Category();
                        c.setName("Fantasia");
                        c.setDescription("Fantasiakirjat");
                        return categoryRepository.save(c);
                    });

            Category horror = categoryRepository.findAll().stream()
                    .filter(c -> "Kauhu".equals(c.getName()))
                    .findFirst()
                    .orElseGet(() -> {
                        Category c = new Category();
                        c.setName("Kauhu");
                        c.setDescription("Kauhukirjat");
                        return categoryRepository.save(c);
                    });

            Category poetry = categoryRepository.findAll().stream()
                    .filter(c -> "Runous".equals(c.getName()))
                    .findFirst()
                    .orElseGet(() -> {
                        Category c = new Category();
                        c.setName("Runous");
                        c.setDescription("Runokirjat");
                        return categoryRepository.save(c);
                    });

            if (bookRepository.findAll().stream().noneMatch(b -> "Taru Sormusten Herrasta".equals(b.getTitle()))) {
                Book book1 = new Book();
                book1.setTitle("Taru Sormusten Herrasta");
                book1.setAuthor("J. R. R. Tolkien");
                book1.setIsbn("9789510403260");
                book1.setPublishDate(LocalDate.of(1954, 7, 29));
                book1.setAvailable(true);
                book1.setCategory(fantasy);
                bookRepository.save(book1);
            }

            if (bookRepository.findAll().stream().noneMatch(b -> "Hohto".equals(b.getTitle()))) {
                Book book2 = new Book();
                book2.setTitle("Hohto");
                book2.setAuthor("Stephen King");
                book2.setIsbn("9789524599188");
                book2.setPublishDate(LocalDate.of(1977, 1, 28));
                book2.setAvailable(false);
                book2.setCategory(horror);
                bookRepository.save(book2);
            }

            if (bookRepository.findAll().stream().noneMatch(b -> "Kootut runot".equals(b.getTitle()))) {
                Book book3 = new Book();
                book3.setTitle("Kootut runot");
                book3.setAuthor("Eino Leino");
                book3.setIsbn("9789511234567");
                book3.setPublishDate(LocalDate.of(1903, 1, 1));
                book3.setAvailable(true);
                book3.setCategory(poetry);
                bookRepository.save(book3);
            }
        };
    }
}