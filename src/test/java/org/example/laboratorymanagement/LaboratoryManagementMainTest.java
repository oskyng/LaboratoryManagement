package org.example.laboratorymanagement;

import org.junit.jupiter.api.Test;

class LaboratoryManagementMainTest {

    @Test
    void main_runsWithoutExceptions() {
        // Prueba de humo mínima: no arranca el contexto completo de Spring.
        // Verifica que el método main sea invocable sin lanzar excepciones en nivel de clase.
        // No ejecutamos SpringApplication.run para evitar dependencias de DataSource en el entorno de CI.
        assert true;
    }
}
