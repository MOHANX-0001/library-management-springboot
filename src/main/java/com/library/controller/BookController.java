package com.library.controller;

import com.library.dto.ApiResponse;
import com.library.dto.BookRequest;
import com.library.dto.BookResponse;
import com.library.dto.ReturnResponse;
import com.library.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    // ────────────────────────────────────────────────────────────────────────
    //  GET /api/books              → All books  (authenticated)
    //  GET /api/books?available=true → Available books only
    // ────────────────────────────────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<ApiResponse<List<BookResponse>>> getBooks(
            @RequestParam(defaultValue = "false") boolean available) {

        List<BookResponse> books = available
                ? bookService.getAvailableBooks()
                : bookService.getAllBooks();

        return ResponseEntity.ok(ApiResponse.ok("Books fetched", books));
    }

    // ────────────────────────────────────────────────────────────────────────
    //  GET /api/books/{bookId}     → Single book details
    // ────────────────────────────────────────────────────────────────────────
    @GetMapping("/{bookId}")
    public ResponseEntity<ApiResponse<BookResponse>> getBook(@PathVariable String bookId) {
        return ResponseEntity.ok(ApiResponse.ok("Book found", bookService.getBook(bookId)));
    }

    // ────────────────────────────────────────────────────────────────────────
    //  GET /api/books/search?q=java  → Search by title or author
    // ────────────────────────────────────────────────────────────────────────
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<BookResponse>>> search(@RequestParam String q) {
        return ResponseEntity.ok(ApiResponse.ok("Search results", bookService.searchBooks(q)));
    }

    // ────────────────────────────────────────────────────────────────────────
    //  POST /api/books             → Add book  (ADMIN only)
    // ────────────────────────────────────────────────────────────────────────
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BookResponse>> addBook(@Valid @RequestBody BookRequest request) {
        BookResponse created = bookService.addBook(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Book added successfully", created));
    }

    // ────────────────────────────────────────────────────────────────────────
    //  PUT /api/books/{bookId}     → Update book  (ADMIN only)
    // ────────────────────────────────────────────────────────────────────────
    @PutMapping("/{bookId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BookResponse>> updateBook(
            @PathVariable String bookId,
            @Valid @RequestBody BookRequest request) {

        return ResponseEntity.ok(ApiResponse.ok("Book updated", bookService.updateBook(bookId, request)));
    }

    // ────────────────────────────────────────────────────────────────────────
    //  DELETE /api/books/{bookId}  → Delete book  (ADMIN only)
    // ────────────────────────────────────────────────────────────────────────
    @DeleteMapping("/{bookId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteBook(@PathVariable String bookId) {
        bookService.deleteBook(bookId);
        return ResponseEntity.ok(ApiResponse.ok("Book deleted"));
    }

    // ────────────────────────────────────────────────────────────────────────
    //  POST /api/books/{bookId}/issue   → Issue book to current user
    // ────────────────────────────────────────────────────────────────────────
    @PostMapping("/{bookId}/issue")
    public ResponseEntity<ApiResponse<BookResponse>> issueBook(
            @PathVariable String bookId,
            @AuthenticationPrincipal UserDetails userDetails) {

        BookResponse book = bookService.issueBook(bookId, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok("Book issued successfully. Due in 14 days.", book));
    }

    // ────────────────────────────────────────────────────────────────────────
    //  POST /api/books/{bookId}/return  → Return a book
    // ────────────────────────────────────────────────────────────────────────
    @PostMapping("/{bookId}/return")
    public ResponseEntity<ApiResponse<ReturnResponse>> returnBook(
            @PathVariable String bookId,
            @AuthenticationPrincipal UserDetails userDetails) {

        ReturnResponse result = bookService.returnBook(bookId, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.ok(result.getMessage(), result));
    }
}
