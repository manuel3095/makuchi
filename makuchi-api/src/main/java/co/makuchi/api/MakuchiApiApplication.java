package co.makuchi.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la API REST de MAKUCHI (tienda La Gran Parada).
 */
@SpringBootApplication
public class MakuchiApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(MakuchiApiApplication.class, args);
    }
}
