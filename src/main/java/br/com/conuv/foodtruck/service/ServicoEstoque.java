package br.com.conuv.foodtruck.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import br.com.conuv.foodtruck.entity.ComposicaoProduto;
import br.com.conuv.foodtruck.entity.Ingrediente;
import br.com.conuv.foodtruck.entity.ItemPedido;
import br.com.conuv.foodtruck.entity.MovimentacaoEstoque;
import br.com.conuv.foodtruck.entity.Pedido;
import br.com.conuv.foodtruck.exception.DadosInvalidosException;
import br.com.conuv.foodtruck.exception.RecursoNaoEncontradoException;
import br.com.conuv.foodtruck.repository.ComposicaoProdutoRepository;
import br.com.conuv.foodtruck.repository.IngredienteRepository;
import br.com.conuv.foodtruck.repository.MovimentacaoEstoqueRepository;

@Service
public class ServicoEstoque {

    private final IngredienteRepository ingredienteRepository;
    private final ComposicaoProdutoRepository composicaoRepository;
    private final MovimentacaoEstoqueRepository movimentacaoRepository;
    private final ServicoIntegracaoLambda servicoIntegracaoLambda;

    public ServicoEstoque(
            IngredienteRepository ingredienteRepository,
            ComposicaoProdutoRepository composicaoRepository,
            MovimentacaoEstoqueRepository movimentacaoRepository,
            ServicoIntegracaoLambda servicoIntegracaoLambda) {

        this.ingredienteRepository = ingredienteRepository;
        this.composicaoRepository = composicaoRepository;
        this.movimentacaoRepository = movimentacaoRepository;
        this.servicoIntegracaoLambda = servicoIntegracaoLambda;
    }

    @Transactional
    public void descontarEstoque(Pedido pedido) {

        Map<Long, BigDecimal> consumo = new HashMap<>();

        for (ItemPedido item : pedido.getItens()) {

            List<ComposicaoProduto> composicoes =
                    composicaoRepository.findByProdutoId(
                            item.getProduto().getId());

            for (ComposicaoProduto composicao : composicoes) {

                Ingrediente ingrediente = composicao.getIngrediente();

                boolean removido = item.getIngredientesRemovidos() != null
                        && item.getIngredientesRemovidos()
                                .stream()
                                .anyMatch(nome -> nome != null
                                        && nome.trim().equalsIgnoreCase(
                                                ingrediente.getNome().trim()));

                if (removido) {
                    continue;
                }

                BigDecimal quantidade = composicao.getQuantidadeUtilizada()
                        .multiply(BigDecimal.valueOf(item.getQuantidade()));

                consumo.merge(
                        ingrediente.getId(),
                        quantidade,
                        BigDecimal::add);
            }
        }

        List<Ingrediente> ingredientesAtualizados = new ArrayList<>();

        consumo.keySet().stream()
                .sorted(Comparator.naturalOrder())
                .forEach(ingredienteId -> {

                    Ingrediente ingrediente = ingredienteRepository
                            .buscarPorIdComBloqueio(ingredienteId)
                            .orElseThrow(() ->
                                    new RecursoNaoEncontradoException(
                                            "Ingrediente não encontrado: "
                                                    + ingredienteId));

                    BigDecimal quantidade = consumo.get(ingredienteId);

                    if (ingrediente.getQuantidadeDisponivel()
                            .compareTo(quantidade) < 0) {

                        throw new DadosInvalidosException(
                                "Estoque insuficiente de "
                                        + ingrediente.getNome()
                                        + ". Disponível: "
                                        + ingrediente.getQuantidadeDisponivel()
                                        + ", necessário: "
                                        + quantidade);
                    }

                    ingrediente.setQuantidadeDisponivel(
                            ingrediente.getQuantidadeDisponivel()
                                    .subtract(quantidade));

                    ingredientesAtualizados.add(ingrediente);

                    MovimentacaoEstoque movimentacao =
                            new MovimentacaoEstoque();

                    movimentacao.setPedidoId(pedido.getId());
                    movimentacao.setIngredienteId(ingrediente.getId());
                    movimentacao.setIngredienteNome(ingrediente.getNome());
                    movimentacao.setUnidadeMedida(
                            ingrediente.getUnidadeMedida());
                    movimentacao.setQuantidade(quantidade);
                    movimentacao.setTipo("SAIDA");
                    movimentacao.setDataMovimentacao(LocalDateTime.now());
                    movimentacao.setEstornada(false);

                    movimentacaoRepository.save(movimentacao);
                });

        if (!ingredientesAtualizados.isEmpty()) {

            List<Ingrediente> snapshot =
                    List.copyOf(ingredientesAtualizados);

            TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {

                        @Override
                        public void afterCommit() {
                            servicoIntegracaoLambda.verificarEstoque(snapshot);
                        }
                    });
        }
    }

    @Transactional
    public void estornarEstoque(Long pedidoId) {

        List<MovimentacaoEstoque> movimentacoes =
                movimentacaoRepository.findByPedidoId(pedidoId);

        for (MovimentacaoEstoque movimentacao : movimentacoes) {

            if (!"SAIDA".equals(movimentacao.getTipo())
                    || movimentacao.isEstornada()) {
                continue;
            }

            Ingrediente ingrediente = ingredienteRepository
                    .buscarPorIdComBloqueio(
                            movimentacao.getIngredienteId())
                    .orElseThrow(() ->
                            new RecursoNaoEncontradoException(
                                    "Ingrediente não encontrado: "
                                            + movimentacao.getIngredienteId()));

            ingrediente.setQuantidadeDisponivel(
                    ingrediente.getQuantidadeDisponivel()
                            .add(movimentacao.getQuantidade()));

            movimentacao.setEstornada(true);

            MovimentacaoEstoque estorno = new MovimentacaoEstoque();

            estorno.setPedidoId(pedidoId);
            estorno.setIngredienteId(ingrediente.getId());
            estorno.setIngredienteNome(ingrediente.getNome());
            estorno.setUnidadeMedida(ingrediente.getUnidadeMedida());
            estorno.setQuantidade(movimentacao.getQuantidade());
            estorno.setTipo("ESTORNO");
            estorno.setDataMovimentacao(LocalDateTime.now());
            estorno.setEstornada(false);

            movimentacaoRepository.save(estorno);
        }
    }
}
