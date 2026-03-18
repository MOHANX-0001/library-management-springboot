package com.library.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String bookId;       // Custom book ID (e.g., "01", "02")

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Builder.Default
    @Column(nullable = false)
    private boolean isIssued = false;

    private String issuedTo;     // Username of the borrower

    private LocalDate dueDate;

    // ── Business Logic Methods ──────────────────

    public void issue(String username) {
        this.isIssued = true;
        this.issuedTo = username;
        this.dueDate = LocalDate.now().plusDays(14);
    }

    public void returnBook() {
        this.isIssued = false;
        this.issuedTo = null;
        this.dueDate = null;
    }
}
