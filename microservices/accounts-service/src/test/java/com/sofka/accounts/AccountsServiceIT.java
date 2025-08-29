package com.sofka.accounts;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.test.context.ContextConfiguration;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Testcontainers
@SpringBootTest
@AutoConfigureMockMvc
@ContextConfiguration(initializers = AccountsServiceIT.Initializer.class)
public class AccountsServiceIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("accounts_db")
            .withUsername("test")
            .withPassword("test");

    static class Initializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {
        @Override
        public void initialize(ConfigurableApplicationContext ctx) {
            postgres.start();
            TestPropertyValues.of(
                    "spring.datasource.url=" + postgres.getJdbcUrl(),
                    "spring.datasource.username=" + postgres.getUsername(),
                    "spring.datasource.password=" + postgres.getPassword()
            ).applyTo(ctx.getEnvironment());
        }
    }

    @Autowired
    private MockMvc mvc;

    private String numeroCuenta;

    @BeforeEach
    void setup() throws Exception {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 27);
        numeroCuenta = "TEST-" + suffix;
        String body = """
            {
              "numeroCuenta":"%s",
              "tipoCuenta":"AHORRO",
              "saldoInicial":100.00,
              "estado": true,
              "clienteUuid":"00000000-0000-0000-0000-000000000001"
            }
            """.formatted(numeroCuenta);

        mvc.perform(post("/cuentas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());
    }

    @Test
    void retiro_sin_fondos_debe_retornar_422() throws Exception {
        String retiro = """
                { "numeroCuenta":"%s", "tipoMovimiento":"RETIRO", "valor": 200.00 }
                """.formatted(numeroCuenta);

        mvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(retiro))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("Saldo no disponible"));
    }

    @Test
    void deposito_luego_retiro_valido_debe_retornar_200() throws Exception {
        String deposito = """
                { "numeroCuenta":"%s", "tipoMovimiento":"DEPOSITO", "valor": 150.00 }
                """.formatted(numeroCuenta);

        mvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(deposito))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldo").value(250.00));

        String retiro = """
                { "numeroCuenta":"%s", "tipoMovimiento":"RETIRO", "valor": 120.00 }
                """.formatted(numeroCuenta);

        mvc.perform(post("/movimientos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(retiro))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.saldo").value(130.00));
    }
}
