package com.library.service;

import com.library.dto.BookRequest;
import com.library.dto.BookResponse;
import com.library.dto.ReturnResponse;
import com.library.exception.BookAlreadyIssuedException;
import com.library.exception.BookNotFoundException;
import com.library.exception.IssueLimitExceededException;
import com.library.model.Book;
import com.library.model.Transaction;
import com.library.repository.BookRepository;
import com.library.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private static final int  MAX_BOOKS_PER_USER = 3;
    private static final long FINE_PER_DAY_RS    = 10L;

    private final BookRepository       bookRepository;
    private final TransactionRepository transactionRepository;

    // ── View All Books ───────────────────────────────────────────────────────

    public List<BookResponse> getAllBooks() {
        return bookRepository.findAll()
                .stream().map(BookResponse::new).toList();
    }

    // ── View Available Books ─────────────────────────────────────────────────

    public List<BookResponse> getAvailableBooks() {
        return bookRepository.findByIsIssuedFalse()
                .stream().map(BookResponse::new).toList();
    }

    // ── Search Books ─────────────────────────────────────────────────────────

    public List<BookResponse> searchBooks(String keyword) {
        return bookRepository.searchByKeyword(keyword)
                .stream().map(BookResponse::new).toList();
    }

    // ── Get Single Book ──────────────────────────────────────────────────────

    public BookResponse getBook(String bookId) {
        Book book = bookRepository.findByBookId(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));
        return new BookResponse(book);
    }

    // ── Add Book (ADMIN only) ────────────────────────────────────────────────

    public BookResponse addBook(BookRequest request) {
        Book book = Book.builder()
                .bookId(request.getBookId())
                .title(request.getTitle())
                .author(request.getAuthor())
                .isIssued(false)
                .build();
        return new BookResponse(bookRepository.save(book));
    }

    // ── Update Book (ADMIN only) ─────────────────────────────────────────────

    public BookResponse updateBook(String bookId, BookRequest request) {
        Book book = bookRepository.findByBookId(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());

        return new BookResponse(bookRepository.save(book));
    }

    // ── Delete Book (ADMIN only) ─────────────────────────────────────────────

    public void deleteBook(String bookId) {
        Book book = bookRepository.findByBookId(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));
        bookRepository.delete(book);
    }

    // ── Issue Book ───────────────────────────────────────────────────────────

    @Transactional
    public BookResponse issueBook(String bookId, String username) {
        // Check issue limit
        long held = bookRepository.countByIssuedToAndIsIssuedTrue(username);
        if (held >= MAX_BOOKS_PER_USER) {
            throw new IssueLimitExceededException();
        }

        Book book = bookRepository.findByBookId(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        if (book.isIssued()) {
            throw new BookAlreadyIssuedException(book.getTitle());
        }

        book.issue(username);
        bookRepository.save(book);

        // Log transaction
        saveTransaction(username, book, Transaction.TransactionType.ISSUE, null);

        return new BookResponse(book);
    }

    // ── Return Book ──────────────────────────────────────────────────────────

    @Transactional
    public ReturnResponse returnBook(String bookId, String username) {
        Book book = bookRepository.findByBookId(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        if (!book.isIssued() || !username.equals(book.getIssuedTo())) {
            throw new RuntimeException("This book is not issued to you.");
        }

        LocalDate due      = book.getDueDate();
        LocalDate today    = LocalDate.now();
        long      lateDays = ChronoUnit.DAYS.between(due, today);
        Long      fine     = null;

        if (today.isAfter(due)) {
            fine = lateDays * FINE_PER_DAY_RS;
        }

        saveTransaction(username, book, Transaction.TransactionType.RETURN, fine);

        book.returnBook();
        bookRepository.save(book);

        String msg = fine != null
                ? "Book returned late. Fine: ₹" + fine
                : "Book returned successfully.";

        return new ReturnResponse(msg, fine != null, fine, due.toString(), Math.max(lateDays, 0));
    }

    // ── Private Helper ───────────────────────────────────────────────────────

    private void saveTransaction(String username, Book book,
                                 Transaction.TransactionType type, Long fine) {
        Transaction tx = Transaction.builder()
                .username(username)
                .bookId(book.getBookId())
                .bookTitle(book.getTitle())
                .type(type)
                .fineAmount(fine)
                .build();
        transactionRepository.save(tx);
    }
}
