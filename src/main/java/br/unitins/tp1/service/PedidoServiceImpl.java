package br.unitins.tp1.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import br.unitins.tp1.dto.CriarPedidoDTO;
import br.unitins.tp1.dto.ItemPedidoDTO;
import br.unitins.tp1.exception.BusinessValidationException;
import br.unitins.tp1.model.ItemPedido;
import br.unitins.tp1.model.Pagamento;
import br.unitins.tp1.model.Pedido;
import br.unitins.tp1.model.PlanoAcesso;
import br.unitins.tp1.model.StatusPagamento;
import br.unitins.tp1.model.StatusPedido;
import br.unitins.tp1.model.Usuario;
import br.unitins.tp1.repository.PedidoRepository;
import br.unitins.tp1.repository.PlanoAcessoRepository;
import br.unitins.tp1.repository.UsuarioRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.Response;

@ApplicationScoped
public class PedidoServiceImpl implements PedidoService {

    @Inject
    PedidoRepository repository;

    @Inject
    UsuarioRepository usuarioRepository;

    @Inject
    PlanoAcessoRepository planoRepository;

    @Override
    @Transactional
    public Pedido criar(Long compradorId, CriarPedidoDTO dto) {
        Usuario comprador = usuarioRepository.findById(compradorId);
        if (comprador == null) {
            throw new NotFoundException("Comprador nao encontrado.");
        }

        Pedido pedido = new Pedido();
        pedido.setNumero("PED-" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase());
        pedido.setDataPedido(LocalDateTime.now());
        pedido.setStatus(StatusPedido.ABERTO);
        pedido.setComprador(comprador);

        Set<Long> planosInformados = new HashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        for (ItemPedidoDTO itemDTO : dto.itens()) {
            if (!planosInformados.add(itemDTO.planoId())) {
                throw new BadRequestException("Um plano nao pode aparecer duas vezes no mesmo pedido.");
            }
            PlanoAcesso plano = planoRepository.findById(itemDTO.planoId());
            if (plano == null) {
                throw new NotFoundException("Plano de acesso nao encontrado: " + itemDTO.planoId());
            }
            if (!Boolean.TRUE.equals(plano.getAtivo())) {
                throw conflito("O plano " + plano.getNome() + " nao esta disponivel.");
            }

            ItemPedido item = new ItemPedido();
            item.setPlano(plano);
            item.setQuantidade(itemDTO.quantidade());
            item.setValorUnitario(plano.getValor());
            item.setDuracaoDiasUnitario(plano.getDuracaoDias());
            pedido.adicionarItem(item);
            total = total.add(plano.getValor().multiply(BigDecimal.valueOf(itemDTO.quantidade())));
        }

        pedido.setValorTotal(total);
        Pagamento pagamento = new Pagamento();
        pagamento.setValor(total);
        pagamento.setForma(dto.formaPagamento());
        pagamento.setStatus(StatusPagamento.PENDENTE);
        pedido.setPagamento(pagamento);
        repository.persist(pedido);
        return pedido;
    }

    @Override
    public Pedido buscarVisivel(Long pedidoId, Long usuarioId, boolean podeGerenciar) {
        Pedido pedido = obter(pedidoId);
        if (!podeGerenciar && !pedido.getComprador().getId().equals(usuarioId)) {
            throw new NotFoundException("Pedido nao encontrado.");
        }
        return pedido;
    }

    @Override
    public List<Pedido> listarDoComprador(Long compradorId) {
        return repository.findByComprador(compradorId);
    }

    @Override
    public List<Pedido> listarTodos(StatusPedido status) {
        return status == null
                ? repository.findAllWithDetails()
                : repository.findByStatus(status);
    }

    @Override
    @Transactional
    public Pedido cancelar(Long pedidoId, Long usuarioId, boolean podeGerenciar) {
        Pedido pedido = buscarVisivel(pedidoId, usuarioId, podeGerenciar);
        if (pedido.getStatus() != StatusPedido.ABERTO) {
            throw conflito("Somente pedidos abertos podem ser cancelados.");
        }
        pedido.setStatus(StatusPedido.CANCELADO);
        return pedido;
    }

    public Pedido obter(Long id) {
        Pedido pedido = repository.findByIdWithDetails(id);
        if (pedido == null) {
            throw new NotFoundException("Pedido nao encontrado.");
        }
        return pedido;
    }

    private BusinessValidationException conflito(String mensagem) {
        return new BusinessValidationException(Response.Status.CONFLICT, mensagem, null);
    }
}
