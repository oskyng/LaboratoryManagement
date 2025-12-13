package org.example.laboratorymanagement;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class LaboratoryManagementApplicationTests {

    @Disabled("Evitamos levantar el ApplicationContext completo en pruebas unitarias")
    @Test
    void contextLoads() {
        // Este test se deshabilita para no requerir un DataSource real ni levantar el contexto completo.
    }

}
