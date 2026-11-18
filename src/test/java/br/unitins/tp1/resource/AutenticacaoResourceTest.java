package br.unitins.tp1.resource;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Set;
import java.util.UUID;

import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.PessoaRepository;
import br.unitins.tp1.service.UsuarioService;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static io.restassured.RestAssured.given;

@QuarkusTest
public class AutenticacaoResourceTest {

    @Inject
    UsuarioService usuarioService;

    @Inject
    PessoaRepository pessoaRepository;

    private String tokenAdmin;

    @BeforeEach
    public void prepararUsuarioAdministrador() {
        Usuario admin = new Usuario();
        admin.setLogin("admin-" + UUID.randomUUID());
        admin.setSenha("senha-admin");
        admin.setPessoa(pessoaRepository.findById(1L));
        admin.setPerfis(Set.of(Perfil.ADM));
        admin = usuarioService.criar(admin);
        tokenAdmin = usuarioService.gerarToken(admin);
    }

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
    public void testTokenAssinadoComRS256() {
        String header = new String(
                Base64.getUrlDecoder().decode(tokenAdmin.split("\\.")[0]),
                StandardCharsets.UTF_8);

        assertTrue(header.contains("\"alg\":\"RS256\""));
    }
    
    @Test
    public void testCriarUsuarioSemAutenticacao() {
        given()
            .contentType(ContentType.JSON)
            .body("""
                {
                  "login": "novo-usuario",
                  "senha": "senha123",
                  "pessoaId": 1,
                  "perfis": ["PACIENTE"],
                  "pacienteId": 1
                }
                """)
            .when()
            .post("/auth/usuarios")
            .then()
            .statusCode(401);
    }

    @Test
    public void testCriarUsuarioComMultiplosPerfis() {
        String login = "usuario-" + UUID.randomUUID();

        given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + tokenAdmin)
            .body("""
                {
                  "login": "%s",
                  "senha": "senha123",
                  "pessoaId": 1,
                  "perfis": ["ADM", "ATENDENTE", "PACIENTE"],
                  "pacienteId": 1
                }
                """.formatted(login))
            .when()
            .post("/auth/usuarios")
            .then()
            .statusCode(201)
            .body("login", org.hamcrest.Matchers.is(login))
            .body("perfis.size()", org.hamcrest.Matchers.is(3));

        given()
            .contentType(ContentType.JSON)
            .body("""
                {
                  "login": "%s",
                  "senha": "senha123"
                }
                """.formatted(login))
            .when()
            .post("/auth/login")
            .then()
            .statusCode(200)
            .body("perfis.size()", org.hamcrest.Matchers.is(3));
    }

    @Test
    public void testCriarUsuarioRejeitaPacienteDeOutraPessoa() {
        given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + tokenAdmin)
            .body("""
                {
                  "login": "usuario-vinculo-invalido",
                  "senha": "senha123",
                  "pessoaId": 2,
                  "perfis": ["PACIENTE"],
                  "pacienteId": 1
                }
                """)
            .when()
            .post("/auth/usuarios")
            .then()
            .statusCode(400);
    }

    @Test
    public void testCriarUsuarioComPerfilPsicologo() {
        String login = "psicologo-" + UUID.randomUUID();

        given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + tokenAdmin)
            .body("""
                {
                  "login": "%s",
                  "senha": "senha123",
                  "pessoaId": 6,
                  "perfis": ["PSICO", "ATENDENTE"],
                  "psicologoId": 1
                }
                """.formatted(login))
            .when()
            .post("/auth/usuarios")
            .then()
            .statusCode(201)
            .body("perfis.size()", org.hamcrest.Matchers.is(2));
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
