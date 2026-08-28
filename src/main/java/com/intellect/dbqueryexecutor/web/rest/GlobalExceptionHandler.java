package com.intellect.dbqueryexecutor.web.rest;

import java.util.Collections;

import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.intellect.dbqueryexecutor.dto.QueryResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<QueryResponse> handleDataAccessException(
            DataAccessException e) {

        return ResponseEntity.badRequest().body(
                new QueryResponse(
                        false,
                        Collections.emptyList(),
                        -1,
                        Collections.emptyList(),
                        e.getMessage()
                )
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<QueryResponse> handleIllegalArgument(
            IllegalArgumentException e) {

        return ResponseEntity.badRequest().body(
                new QueryResponse(
                        false,
                        Collections.emptyList(),
                        -1,
                        Collections.emptyList(),
                        e.getMessage()
                )
        );
    }
}