package com.library.dto;

import com.library.model.Book;
import lombok.Data;

@Data
public class BookResponse {
    private Long id;
    private String bookId;
    private String title;
    private String author;
    private boolean isIssued;
    private String issuedTo;
    private String dueDate;
    private String status;

    public BookResponse(Book b) {
        this.id       = b.getId();
        this.bookId   = b.getBookId();
        this.title    = b.getTitle();
        this.author   = b.getAuthor();
        this.isIssued = b.isIssued();
        this.issuedTo = b.getIssuedTo();
        this.dueDate  = b.getDueDate() != null ? b.getDueDate().toString() : null;
        this.status   = b.isIssued()
                ? "Issued to: " + b.getIssuedTo() + " | Due: " + b.getDueDate()
                : "Available";
    }
}
