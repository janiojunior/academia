package br.unitins.tp1.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Test;

import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
class PsicologoResourceTest {

    @Test
    void listarEBuscarPorNomeRetornaPsicologos() {
        given()
                .when().get("/psicologos")
                .then()
                .statusCode(200)
                .body("nome", hasItem("Fabiana Costa Melo"));

        given()
                .queryParam("nome", "FABiana")
                .when().get("/psicologos/search")
                .then()
                .statusCode(200)
                .body("nome", hasItem("Fabiana Costa Melo"));
    }

    @Test
    void criarAtualizarEBuscarPsicologo() {
        Map<String, String> psicologo = dadosPsicologo("Psicologo");
        Long id = criarPsicologo(psicologo);

        try {
            Map<String, String> atualizado = dadosPsicologo("Psicologo atualizado");
            given()
                    .contentType("application/json")
                    .body(atualizado)
                    .when().put("/psicologos/" + id)
                    .then()
                    .statusCode(204);

            given()
                    .when().get("/psicologos/" + id)
                    .then()
                    .statusCode(200)
                    .body("nome", equalTo(atualizado.get("nome")))
                    .body("crp", equalTo(atualizado.get("crp")));
        } finally {
            excluirPsicologo(id);
        }
    }

    @Test
    void pessoaPodeSerPacienteEPsicologo() {
        Map<String, String> dadosPaciente = dadosPaciente("Pessoa com dois papeis");
        Long pacienteId = criarPaciente(dadosPaciente);
        Number pessoaIdRetornado = given()
                .when().get("/pacientes/" + pacienteId)
                .then()
                .statusCode(200)
                .extract()
                .path("pessoaId");
        Long pessoaId = pessoaIdRetornado.longValue();

        Long psicologoId = null;
        try {
            Map<String, String> dadosPsicologo = new HashMap<>(dadosPsicologo("Pessoa com dois papeis"));
            dadosPsicologo.put("pessoaId", pessoaId.toString());
            dadosPsicologo.put("nome", dadosPaciente.get("nome"));
            dadosPsicologo.put("cpf", dadosPaciente.get("cpf"));
            dadosPsicologo.put("email", dadosPaciente.get("email"));
            psicologoId = criarPsicologo(dadosPsicologo);

            given()
                    .when().get("/psicologos/" + psicologoId)
                    .then()
                    .statusCode(200)
                    .body("pessoaId", equalTo(pessoaId.intValue()))
                    .body("cpf", equalTo(dadosPaciente.get("cpf")));
        } finally {
            if (psicologoId != null) {
                excluirPsicologo(psicologoId);
            }
            excluirPaciente(pacienteId);
        }
    }

    @Test
    void rejeitarDadosInvalidosEIdsInexistentes() {
        given()
                .contentType("application/json")
                .body(Map.of("nome", " ", "cpf", "123", "email", "x", "crp", ""))
                .when().post("/psicologos")
                .then()
                .statusCode(400);

        given()
                .when().get("/psicologos/9223372036854775807")
                .then()
                .statusCode(404);

        given()
                .contentType("application/json")
                .body(dadosPsicologo("Psicologo inexistente"))
                .when().put("/psicologos/9223372036854775807")
                .then()
                .statusCode(404);

        given()
                .when().delete("/psicologos/9223372036854775807")
                .then()
                .statusCode(404);
    }

    @Test
    void excluirPsicologoCriadoRetorna204() {
        Long id = criarPsicologo(dadosPsicologo("Psicologo para excluir"));

        given()
                .when().delete("/psicologos/" + id)
                .then()
                .statusCode(204);

        given()
                .when().get("/psicologos/" + id)
                .then()
                .statusCode(404);
    }

    private Long criarPsicologo(Map<String, String> psicologo) {
        Object id = given()
                .contentType("application/json")
                .body(psicologo)
                .when().post("/psicologos")
                .then()
                .statusCode(201)
                .body("nome", equalTo(psicologo.get("nome")))
                .extract()
                .path("id");
        return ((Number) id).longValue();
    }

    private Map<String, String> dadosPsicologo(String prefixo) {
        long unique = Math.abs(System.nanoTime());
        return Map.of(
                "nome", prefixo + " " + unique,
                "cpf", String.format("%011d", unique % 100_000_000_000L),
                "email", "psicologo" + unique + "@example.com",
                "crp", "CRP-" + unique);
    }

    private Map<String, String> dadosPaciente(String prefixo) {
        long unique = Math.abs(System.nanoTime());
        return Map.of(
                "nome", prefixo + " " + unique,
                "cpf", String.format("%011d", unique % 100_000_000_000L),
                "email", "paciente" + unique + "@example.com",
                "telefone", "6399" + String.format("%07d", unique % 10_000_000L),
                "endereco", "Rua de teste numero " + unique);
    }

    private Long criarPaciente(Map<String, String> paciente) {
        Object id = given()
                .contentType("application/json")
                .body(paciente)
                .when().post("/pacientes")
                .then()
                .statusCode(201)
                .body("nome", equalTo(paciente.get("nome")))
                .extract()
                .path("id");
        return ((Number) id).longValue();
    }

    private void excluirPsicologo(Long id) {
        given().when().delete("/psicologos/" + id);
    }

    private void excluirPaciente(Long id) {
        given().when().delete("/pacientes/" + id);
    }
}