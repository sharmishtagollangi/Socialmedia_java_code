package com.example.socialapp.web;
import org.springframework.http.*; import org.springframework.web.bind.MethodArgumentNotValidException; import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest; import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;
import org.springframework.web.server.ResponseStatusException; import java.net.URI;
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {
 @Override protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,HttpHeaders h,HttpStatusCode s,WebRequest r){
  ProblemDetail p=ProblemDetail.forStatus(s);p.setTitle("Validation failed");p.setDetail(ex.getBindingResult().getFieldErrors().stream().map(e->e.getField()+": "+e.getDefaultMessage()).findFirst().orElse("Invalid request"));return ResponseEntity.status(s).body(p);
 }
 @ExceptionHandler(ResponseStatusException.class) ResponseEntity<ProblemDetail> status(ResponseStatusException e){ProblemDetail p=ProblemDetail.forStatusAndDetail(e.getStatusCode(),e.getReason()==null?"Request failed":e.getReason());p.setTitle("Request failed");return ResponseEntity.status(e.getStatusCode()).body(p);}
 @ExceptionHandler(IllegalArgumentException.class) ResponseEntity<ProblemDetail> bad(IllegalArgumentException e){ProblemDetail p=ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,e.getMessage());return ResponseEntity.badRequest().body(p);}
}
