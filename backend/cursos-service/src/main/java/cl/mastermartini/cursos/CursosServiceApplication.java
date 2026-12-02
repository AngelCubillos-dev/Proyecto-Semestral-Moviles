package cl.mastermartini.cursos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** móvil Master Martini (puerto 8082). */
@SpringBootApplication
public class CursosServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CursosServiceApplication.class, args);
    }
}
