package com.eventrental.service;

/** Помилка збереження позиції у сховищі. */
public class PositionStorageException extends RuntimeException {
    public PositionStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
