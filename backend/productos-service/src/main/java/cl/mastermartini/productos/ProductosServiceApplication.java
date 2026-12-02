package cl.mastermartini.productos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Catálogo de productos de Master Martini (puerto 8085). */
@SpringBootApplication
public class ProductosServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProductosServiceApplication.class, args);
    }
}
