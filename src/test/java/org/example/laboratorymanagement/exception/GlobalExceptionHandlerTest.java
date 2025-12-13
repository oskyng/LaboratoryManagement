package org.example.laboratorymanagement.exception;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleValidationErrors_returnsBadRequestAndErrorsMap() {
        BindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "obj");
        bindingResult.addError(new FieldError("obj", "name", "must not be blank"));
        bindingResult.addError(new FieldError("obj", "email", "must be a well-formed email address"));

        MethodArgumentNotValidException ex = Mockito.mock(MethodArgumentNotValidException.class);
        Mockito.when(ex.getBindingResult()).thenReturn(bindingResult);

        var response = handler.handleValidationErrors(ex);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(400, body.get("status"));
        assertTrue(body.containsKey("timestamp"));
        assertTrue(body.containsKey("errores"));
        @SuppressWarnings("unchecked")
        Map<String, String> errores = (Map<String, String>) body.get("errores");
        assertEquals(2, errores.size());
        assertTrue(errores.containsKey("name"));
        assertTrue(errores.containsKey("email"));
    }

    @Test
    void handleResourceNotFound_returns404AndMessage() {
        ResourceNotFoundException ex = new ResourceNotFoundException("no existe");
        WebRequest request = Mockito.mock(WebRequest.class);
        Mockito.when(request.getDescription(false)).thenReturn("uri=/api/test");

        var response = handler.handleResourceNotFound(ex, request);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(404, body.get("status"));
        assertEquals("no existe", body.get("error"));
        assertEquals("/api/test", body.get("path"));
        assertTrue(body.containsKey("timestamp"));
    }

    @Test
    void handleGeneralException_returns500() {
        Exception ex = new Exception("boom");
        WebRequest request = Mockito.mock(WebRequest.class);
        Mockito.when(request.getDescription(false)).thenReturn("uri=/api/x");

        var response = handler.handleGeneralException(ex, request);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(500, body.get("status"));
        assertTrue(((String) body.get("error")).contains("boom"));
        assertEquals("/api/x", body.get("path"));
        assertTrue(body.containsKey("timestamp"));
    }
}
