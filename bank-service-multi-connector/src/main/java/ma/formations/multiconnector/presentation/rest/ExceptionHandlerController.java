package ma.formations.multiconnector.presentation.rest;

import ma.formations.multiconnector.service.exception.BusinessException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.*;
import java.util.List;
@RestControllerAdvice(basePackages="ma.formations.multiconnector.presentation.rest")
public class ExceptionHandlerController {
    public record ErrorResponse(String message,List<String> details){}
    @ExceptionHandler(BusinessException.class) public ResponseEntity<ErrorResponse> business(BusinessException e){return ResponseEntity.badRequest().body(new ErrorResponse("Functional errors",List.of(e.getMessage())));}
    @ExceptionHandler(MethodArgumentNotValidException.class) public ResponseEntity<ErrorResponse> validation(MethodArgumentNotValidException e){return ResponseEntity.badRequest().body(new ErrorResponse("Validation Failed",e.getBindingResult().getFieldErrors().stream().map(x->x.getField()+": "+x.getDefaultMessage()).toList()));}
}
