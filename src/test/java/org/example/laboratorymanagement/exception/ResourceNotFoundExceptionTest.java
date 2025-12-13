package org.example.laboratorymanagement.exception;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResourceNotFoundExceptionTest {

    @Test
    void message_isPropagated() {
        ResourceNotFoundException ex = new ResourceNotFoundException("No encontrado");
        assertEquals("No encontrado", ex.getMessage());
    }
}
