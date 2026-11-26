/*
 * SPDX-License-Identifier: LicenseRef-PolyForm-Strict-1.0.0 OR LicenseRef-PolyForm-Free-Trial-1.0.0
 * Copyright (c) 2026 Onibex, LLC. All rights reserved.
 *
 * Part of Onibex OneConnect - Builder.
 * Source-available under PolyForm Strict 1.0.0 / PolyForm Free Trial 1.0.0.
 * Commercial licenses: contact@onibex.com - see LICENSE.md.
 */

package com.onibex.oneconnect.builder.domain.exception;

import com.onibex.oneconnect.builder.domain.workspace.dto.ErrorResponse;
import com.onibex.oneconnect.builder.domain.exception.customExceptions.NotAllowException;
import com.onibex.oneconnect.builder.domain.exception.customExceptions.NotFoundException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.List;
import java.util.stream.Collectors;

@ControllerAdvice
public class ErrorHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(Exception.class)
    private ResponseEntity<ErrorResponse> handleGenericException(Throwable exception) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setErrors(exception.getMessage() != null ? exception.getMessage() : exception.toString());
        errorResponse.setCode(HttpStatus.INTERNAL_SERVER_ERROR.toString());

        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(NotFoundException.class)
    private ResponseEntity<ErrorResponse> handleNotFoundException(NotFoundException exception) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setErrors(exception.getMessage() != null ? exception.getMessage() : exception.toString());
        errorResponse.setCode(exception.getHttpStatus().toString());

        return new ResponseEntity(errorResponse, exception.getHttpStatus());
    }

    @ExceptionHandler(NotAllowException.class)
    private ResponseEntity<ErrorResponse> handleNotAllowException(NotAllowException exception) {
        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setErrors(exception.getMessage() != null ? exception.getMessage() : exception.toString());
        errorResponse.setCode(exception.getHttpStatus().toString());

        return new ResponseEntity(errorResponse, exception.getHttpStatus());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            final MethodArgumentNotValidException exception, final HttpHeaders headers,
            final HttpStatusCode status, final WebRequest request) {

        List<String> errors = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> String.join(": ", error.getField(), error.getDefaultMessage()))
                .collect(Collectors.toList());

        ErrorResponse errorResponse = new ErrorResponse();
        errorResponse.setErrors(errors.toString());
        errorResponse.setCode(HttpStatus.BAD_REQUEST.toString());

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
}
