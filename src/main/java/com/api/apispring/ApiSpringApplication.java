package com.api.apispring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * PONTO DE ENTRADA DA APLICAÇÃO
 *
 * @SpringBootApplication é uma "meta-annotation" que combina três annotations:
 *                        - @Configuration → esta classe pode declarar @Bean's
 *                        - @EnableAutoConfiguration → Spring Boot configura
 *                        automaticamente beans
 *                        com base nas dependências presentes no classpath
 *                        (ex: detecta postgresql → configura DataSource)
 *                        - @ComponentScan → varre o pacote atual e subpacotes
 *                        procurando
 *                        @Component, @Service, @Repository, @Controller, etc.
 *
 *                        A Clean Architecture não interfere aqui — esta classe
 *                        é apenas o bootstrap.
 */
@SpringBootApplication
public class ApiSpringApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiSpringApplication.class, args);
    }
}
