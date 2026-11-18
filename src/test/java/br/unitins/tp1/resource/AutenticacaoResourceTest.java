package br.unitins.tp1.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

@QuarkusTest
public class AutenticacaoResourceTest {

    @Test
    public void testLoginComCredenciaisInvalidas() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"login\": \"admin\", \"senha\": \"senhaerrada\"}")
            .when()
            .post("/auth/login")
            .then()
            .statusCode(400);
    }

    @Test
    public void testLoginComUsuarioInexistente() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"login\": \"usuarioInexistente\", \"senha\": \"qualquersenha\"}")
            .when()
            .post("/auth/login")
            .then()
            .statusCode(400);
    }

    @Test
    public void testAcessoPacientesSemAutenticacao() {
        given()
            .when()
            .get("/pacientes")
            .then()
            .statusCode(401);
    }
    
    @Test
    public void testCriacaoUsuarioTeste() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"login\": \"testeuser\", \"senha\": \"teste123\"}")
            .when()
            .post("/auth/criar-usuario-teste")
            .then()
            .statusCode(200);
    }
}
