package cl.mastermartini.cursos.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI documentacion() {
        return new OpenAPI()
                .info(new Info()
                        .title("Master Martini · cursos-service")
                        .description("CRUD de cursos e inscripciones con control de cupos.")
                        .version("1.0.0"));
    }
}
