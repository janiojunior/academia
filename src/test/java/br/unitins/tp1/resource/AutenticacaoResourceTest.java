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
    public void testCriarUsuarioTeste() {
        // Usar timestamp para garantir unicidade
        String login = "usuario_" + System.currentTimeMillis();
        
        given()
            .contentType(ContentType.JSON)
            .body("{\"login\": \"" + login + "\", \"senha\": \"teste123\"}")
            .when()
            .post("/auth/criar-usuario-teste")
            .then()
            .statusCode(200);
    }

    @Test
    public void testObterDadosUsuarioSemAutenticacao() {
        given()
            .contentType(ContentType.JSON)
            .when()
            .get("/auth/me")
            .then()
            .statusCode(401);
    }

    @Test
    public void testAlterarSenhaSemAutenticacao() {
        given()
            .contentType(ContentType.JSON)
            .body("{\"senhaAtual\": \"admin123\", \"novaSenha\": \"novaSenha123\"}")
            .when()
            .put("/auth/alterar-senha")
            .then()
            .statusCode(401);
    }
}
