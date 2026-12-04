package br.com.conuv.foodtruck.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.conuv.foodtruck.dto.ComposicaoProdutoDTO;
import br.com.conuv.foodtruck.entity.ComposicaoProduto;
import br.com.conuv.foodtruck.entity.Ingrediente;
import br.com.conuv.foodtruck.entity.Produto;
import br.com.conuv.foodtruck.exception.DadosInvalidosException;
import br.com.conuv.foodtruck.exception.RecursoNaoEncontradoException;
import br.com.conuv.foodtruck.repository.ComposicaoProdutoRepository;
import br.com.conuv.foodtruck.repository.IngredienteRepository;
import br.com.conuv.foodtruck.repository.ProdutoRepository;

@Service
public class ServicoComposicaoProdutos {

    private final ComposicaoProdutoRepository composicaoRepository;
    private final ProdutoRepository produtoRepository;
    private final IngredienteRepository ingredienteRepository;

    public ServicoComposicaoProdutos(
            ComposicaoProdutoRepository composicaoRepository,
            ProdutoRepository produtoRepository,
            IngredienteRepository ingredienteRepository) {
        this.composicaoRepository = composicaoRepository;
        this.produtoRepository = produtoRepository;
        this.ingredienteRepository = ingredienteRepository;
    }

    @Transactional(readOnly = true)
    public List<ComposicaoProdutoDTO> listarPorProduto(Long produtoId) {

        if (!produtoRepository.existsById(produtoId)) {
            throw new RecursoNaoEncontradoException("Produto não encontrado");
        }

        return composicaoRepository.findByProdutoId(produtoId)
                .stream()
                .map(this::converterParaDTO)
                .toList();
    }

    @Transactional
    public ComposicaoProdutoDTO adicionar(
            Long produtoId,
            Long ingredienteId,
            BigDecimal quantidadeUtilizada) {

        if (quantidadeUtilizada == null
                || quantidadeUtilizada.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DadosInvalidosException(
                    "A quantidade utilizada deve ser maior que zero");
        }

        Produto produto = produtoRepository.findById(produtoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Produto não encontrado"));

        Ingrediente ingrediente = ingredienteRepository.findById(ingredienteId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Ingrediente não encontrado"));

        boolean jaExiste = composicaoRepository.findByProdutoId(produtoId)
                .stream()
                .anyMatch(composicao ->
                        composicao.getIngrediente().getId().equals(ingredienteId));

        if (jaExiste) {
            throw new DadosInvalidosException(
                    "Esse ingrediente já está na composição do produto");
        }

        ComposicaoProduto composicao = new ComposicaoProduto();
        composicao.setProduto(produto);
        composicao.setIngrediente(ingrediente);
        composicao.setQuantidadeUtilizada(quantidadeUtilizada);

        ComposicaoProduto composicaoSalva =
                composicaoRepository.save(composicao);

        return converterParaDTO(composicaoSalva);
    }

    @Transactional
    public void remover(Long composicaoId) {

        ComposicaoProduto composicao = composicaoRepository.findById(composicaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Composição não encontrada"));

        composicaoRepository.delete(composicao);
    }

    private ComposicaoProdutoDTO converterParaDTO(ComposicaoProduto composicao) {

        return new ComposicaoProdutoDTO(
                composicao.getId(),
                composicao.getProduto().getId(),
                composicao.getProduto().getNome(),
                composicao.getIngrediente().getId(),
                composicao.getIngrediente().getNome(),
                composicao.getIngrediente().getUnidadeMedida(),
                composicao.getQuantidadeUtilizada());
    }
}
