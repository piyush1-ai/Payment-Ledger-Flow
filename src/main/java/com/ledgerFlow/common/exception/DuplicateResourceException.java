package com.ledgerFlow.common.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class DuplicateResourceException extends RuntimeException{
    private final HttpStatus Status;
    private final String code;
    public DuplicateResourceException(HttpStatus Status, String code, String message) {
        super(message);
        this.Status = Status;
        this.code = code;
    }
}
