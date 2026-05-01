package com.learneco.app.service;

public class ExceptionMetier extends RuntimeException {
    public ExceptionMetier(String message) {
        super(message);
    }
}
