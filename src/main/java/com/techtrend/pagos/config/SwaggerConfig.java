package com.techtrend.pagos.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuración de OpenAPI / Swagger para Payment Service
 */
@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()

                .addServersItem(new Server()
                        .url("http://localhost:8083")
                        .description("Servidor Local — Pagos"))

                // Información del API
                .info(new Info()
                        .title("API - Microservicio de Pagos")
                        .version("1.0.0")
                        .description("""
                                API REST del microservicio de pagos.
                                
                                Funcionalidades principales:
                                - Gestión de pagos
                                - Consulta por usuario
                                - Consulta por carrito
                                - Consulta por código de transacción
                                """)
                        .contact(new Contact()
                                .name("Equipo TechTrend")
                                .email("soporte@techtrend.com")
                                .url("https://techtrend.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}