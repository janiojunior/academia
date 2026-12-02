package br.unitins.tp1.resource;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import br.unitins.tp1.model.AcessoSistema;
import br.unitins.tp1.model.Perfil;
import br.unitins.tp1.model.PlanoAcesso;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.AcessoSistemaRepository;
import br.unitins.tp1.repository.PessoaRepository;
import br.unitins.tp1.service.PlanoAcessoService;
import br.unitins.tp1.service.UsuarioService;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@QuarkusTest
class EcommerceResourceTest {

    @Inject
    UsuarioService usuarioService;

    @Inject
    PessoaRepository pessoaRepository;

    @Inject
    PlanoAcessoService planoService;

    @Inject
    AcessoSistemaRepository acessoRepository;

    private Usuario admin;
    private Usuario comprador;
    private String tokenAdmin;
    private String tokenComprador;
    private PlanoAcesso plano;

    @BeforeEach
    void prepararCenario() {
        admin = criarUsuario(Perfil.ADM, 1L);
        comprador = criarUsuario(Perfil.PACIENTE, 2L);
        tokenAdmin = usuarioService.gerarToken(admin);
        tokenComprador = usuarioService.gerarToken(comprador);

        plano = new PlanoAcesso();
        plano.setNome("Plano-" + UUID.randomUUID());
        plano.setDescricao("Plano usado nos testes de ecommerce.");
        plano.setValor(new BigDecimal("30.00"));
        plano.setDuracaoDias(30);
        plano.setAtivo(true);
        plano = planoService.create(plano);
    }

    @Test
    void checkoutCalculaTotalEConcedeAcessoAoAprovar() {
        long pedidoId = criarPedido(tokenComprador, plano.getId(), 2);

        given()
                .header("Authorization", "Bearer " + tokenAdmin)
                .when()
                .post("/pedidos/{id}/pagamentos/aprovar", pedidoId)
                .then()
                .statusCode(200)
                .body("status", equalTo("PAGO"))
                .body("valorTotal", equalTo(60.0f))
                .body("pagamento.status", equalTo("APROVADO"));

        given()
                .header("Authorization", "Bearer " + tokenComprador)
                .when()
                .get("/acessos/me")
                .then()
                .statusCode(200)
                .body("$", hasSize(1))
                .body("[0].vigente", equalTo(true))
                .body("[0].planoId", equalTo(plano.getId().intValue()));

        List<AcessoSistema> acessos = acessoRepository.findByUsuario(comprador.getId());
        assertEquals(1, acessos.size());
        assertEquals(60, java.time.Duration.between(
                acessos.getFirst().getDataInicio(),
                acessos.getFirst().getDataFim()).toDays());
    }

    @Test
    void novosAcessosDoMesmoPlanoSaoEncadeados() {
        long primeiroPedido = criarPedido(tokenComprador, plano.getId(), 1);
        long segundoPedido = criarPedido(tokenComprador, plano.getId(), 1);

        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().post("/pedidos/{id}/pagamentos/aprovar", primeiroPedido)
                .then().statusCode(200);
        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().post("/pedidos/{id}/pagamentos/aprovar", segundoPedido)
                .then().statusCode(200);

        List<AcessoSistema> acessos = acessoRepository.findByUsuario(comprador.getId()).stream()
                .filter(acesso -> acesso.getPlano().getId().equals(plano.getId()))
                .toList();
        assertEquals(2, acessos.size());
        assertEquals(acessos.get(0).getDataFim(), acessos.get(1).getDataInicio());
        assertEquals(30, java.time.Duration.between(
                acessos.get(1).getDataInicio(),
                acessos.get(1).getDataFim()).toDays());
    }

    @Test
    void compradorSoConsultaPropriosPedidosENaoOperaPagamento() {
        Usuario outroComprador = criarUsuario(Perfil.PACIENTE, 3L);
        String tokenOutro = usuarioService.gerarToken(outroComprador);
        long pedidoId = criarPedido(tokenComprador, plano.getId(), 1);

        given().header("Authorization", "Bearer " + tokenOutro)
                .when().get("/pedidos/{id}", pedidoId)
                .then().statusCode(404);

        given().header("Authorization", "Bearer " + tokenComprador)
                .when().post("/pedidos/{id}/pagamentos/aprovar", pedidoId)
                .then().statusCode(403);
    }

    @Test
    void pedidoCanceladoNaoPodeSerPago() {
        long pedidoId = criarPedido(tokenComprador, plano.getId(), 1);

        given().header("Authorization", "Bearer " + tokenComprador)
                .when().post("/pedidos/{id}/cancelar", pedidoId)
                .then().statusCode(200)
                .body("status", equalTo("CANCELADO"));

        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().post("/pedidos/{id}/pagamentos/aprovar", pedidoId)
                .then().statusCode(409);
    }

    @Test
    void checkoutRejeitaPlanoInativoEQuantidadeInvalida() {
        planoService.alterarAtivo(plano.getId(), false);

        given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenComprador)
                .body(corpoPedido(plano.getId(), 1))
                .when().post("/pedidos")
                .then().statusCode(409);

        planoService.alterarAtivo(plano.getId(), true);
        given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenComprador)
                .body(corpoPedido(plano.getId(), 0))
                .when().post("/pedidos")
                .then().statusCode(400);
    }

    @Test
    void recusaDePagamentoNaoConcedeAcesso() {
        long pedidoId = criarPedido(tokenComprador, plano.getId(), 1);

        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().post("/pedidos/{id}/pagamentos/recusar", pedidoId)
                .then().statusCode(200)
                .body("status", equalTo("ABERTO"))
                .body("pagamento.status", equalTo("RECUSADO"));

        given().header("Authorization", "Bearer " + tokenComprador)
                .when().get("/acessos/me")
                .then().statusCode(200)
                .body("$", hasSize(0));

        given().header("Authorization", "Bearer " + tokenAdmin)
                .when().post("/pedidos/{id}/pagamentos/aprovar", pedidoId)
                .then().statusCode(409);
    }

    @Test
    void catalogoEInativacaoSaoRestritosAEAtendenteOuAdministrador() {
        Long novoPlanoId = given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + tokenAdmin)
                .body("""
                        {
                          "nome": "Plano REST %s",
                          "descricao": "Criado pela API",
                          "valor": 20.00,
                          "duracaoDias": 15,
                          "ativo": true
                        }
                        """.formatted(UUID.randomUUID()))
                .when().post("/planos-acesso")
                .then().statusCode(201)
                .extract().jsonPath().getLong("id");

        given().header("Authorization", "Bearer " + tokenComprador)
                .when().get("/planos-acesso/{id}", novoPlanoId)
                .then().statusCode(200);

        given().header("Authorization", "Bearer " + tokenComprador)
                .contentType(ContentType.JSON)
                .body("{\"ativo\": false}")
                .when().patch("/planos-acesso/{id}/ativo", novoPlanoId)
                .then().statusCode(403);

        given().header("Authorization", "Bearer " + tokenAdmin)
                .contentType(ContentType.JSON)
                .body("{\"ativo\": false}")
                .when().patch("/planos-acesso/{id}/ativo", novoPlanoId)
                .then().statusCode(200)
                .body("ativo", equalTo(false));

        given().header("Authorization", "Bearer " + tokenComprador)
                .when().get("/planos-acesso/{id}", novoPlanoId)
                .then().statusCode(404);
    }

    private Usuario criarUsuario(Perfil perfil, long pessoaId) {
        Usuario usuario = new Usuario();
        usuario.setLogin(perfil.name().toLowerCase() + "-" + UUID.randomUUID());
        usuario.setSenha("senha123");
        usuario.setPessoa(pessoaRepository.findById(pessoaId));
        usuario.setPerfis(Set.of(perfil));
        return usuarioService.criar(usuario);
    }

    private long criarPedido(String token, long planoId, int quantidade) {
        Long id = given().contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .body(corpoPedido(planoId, quantidade))
                .when().post("/pedidos")
                .then().statusCode(201)
                .body("status", equalTo("ABERTO"))
                .body("pagamento.status", equalTo("PENDENTE"))
                .extract().jsonPath().getLong("id");
        assertNotNull(id);
        return id;
    }

    private String corpoPedido(long planoId, int quantidade) {
        return """
                {
                  "itens": [{"planoId": %d, "quantidade": %d}],
                  "formaPagamento": "PIX"
                }
                """.formatted(planoId, quantidade);
    }
}
