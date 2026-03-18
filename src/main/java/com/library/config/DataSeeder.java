package com.library.config;

import com.library.model.Book;
import com.library.model.Role;
import com.library.model.User;
import com.library.repository.BookRepository;
import com.library.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final BookRepository bookRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUsers();
        seedBooks();
    }

    private void seedUsers() {
        if (userRepository.existsByUsername("admin")) return;

        userRepository.saveAll(List.of(
            User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .role(Role.ADMIN)
                .build(),
            User.builder()
                .username("student")
                .password(passwordEncoder.encode("pass123"))
                .role(Role.STUDENT)
                .build()
        ));
        log.info("✅ Seeded default users: admin / student");
    }

    private void seedBooks() {
        if (bookRepository.count() > 0) return;

        bookRepository.saveAll(List.of(
            book("01", "Java Programming",    "Herbert Schildt"),
            book("02", "Operating Systems",   "Galvin & Silberschatz"),
            book("03", "C Programming",       "Dennis Ritchie"),
            book("04", "Web Development",     "Jon Duckett"),
            book("05", "Data Science",        "Jake VanderPlas"),
            book("06", "Software Systems",    "Ian Sommerville")
        ));
        log.info("✅ Seeded 6 default books");
    }

    private Book book(String bookId, String title, String author) {
        return Book.builder()
                .bookId(bookId)
                .title(title)
                .author(author)
                .isIssued(false)
                .build();
    }
}
