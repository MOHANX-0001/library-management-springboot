package com.library.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ReturnResponse {
    private String message;
    private boolean lateFee;
    private Long fineAmount;    // null = returned on time, else fine in ₹
    private String dueDate;
    private long lateDays;
}
