package com.example.demo.exception;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.ResourceAccessException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Invalid Citizen Request");
        problem.setDetail(ex.getBindingResult().getAllErrors().get(0).getDefaultMessage());
        return problem;
    }

    @ExceptionHandler(ResourceAccessException.class)
    public ProblemDetail handleOllamaDown(ResourceAccessException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.SERVICE_UNAVAILABLE);
        problem.setTitle("Local AI Engine Unavailable");
        problem.setDetail("Could not connect to Ollama on localhost:11434. Ensure Ollama is running.");
        return problem;
    }
}
