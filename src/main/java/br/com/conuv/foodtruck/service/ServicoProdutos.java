package br.com.conuv.foodtruck.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.conuv.foodtruck.entity.Produto;
import br.com.conuv.foodtruck.exception.RecursoNaoEncontradoException;
import br.com.conuv.foodtruck.repository.ProdutoRepository;

@Service
public class ServicoProdutos {

    private final ProdutoRepository produtoRepository;
    private final ServicoImagens servicoImagens;

    public ServicoProdutos(
            ProdutoRepository produtoRepository,
            ServicoImagens servicoImagens) {

        this.produtoRepository = produtoRepository;
        this.servicoImagens = servicoImagens;
    }

    public List<Produto> listarTodos() {
        List<Produto> produtos = produtoRepository.findAll();

        produtos.forEach(this::adicionarUrlImagem);

        return produtos;
    }

    public Produto buscarPorId(Long id) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() ->
                        new RecursoNaoEncontradoException(
                                "Produto não encontrado: " + id));

        adicionarUrlImagem(produto);

        return produto;
    }

    public Produto salvar(Produto produto) {
        Produto salvo = produtoRepository.save(produto);

        adicionarUrlImagem(salvo);

        return salvo;
    }

    @Transactional
    public Produto atualizar(Long id, Produto produto) {

        Produto existente = buscarPorId(id);

        String imagemAntiga = existente.getImagem();

        existente.setNome(produto.getNome());
        existente.setDescricao(produto.getDescricao());
        existente.setPreco(produto.getPreco());

        if (produto.getImagem() != null &&
                !produto.getImagem().isBlank()) {
            existente.setImagem(produto.getImagem());
        }

        List<String> novosIngredientes = produto.getIngredientes() == null
                ? new ArrayList<>()
                : new ArrayList<>(produto.getIngredientes());

        existente.getIngredientes().clear();
        existente.getIngredientes().addAll(novosIngredientes);

        Produto atualizado = produtoRepository.save(existente);

        if (imagemAntiga != null &&
                !imagemAntiga.equals(atualizado.getImagem())) {
            servicoImagens.excluirImagem(imagemAntiga);
        }

        adicionarUrlImagem(atualizado);

        return atualizado;
    }

    public void excluir(Long id) {
        Produto produto = buscarPorId(id);

        if (produto.getImagem() != null) {
            servicoImagens.excluirImagem(produto.getImagem());
        }

        produtoRepository.delete(produto);
    }

    private void adicionarUrlImagem(Produto produto) {
        if (produto.getImagem() != null &&
                !produto.getImagem().isBlank()) {

            produto.setImagemUrl(
                    servicoImagens.gerarUrlTemporaria(
                            produto.getImagem()));
        }
    }
}
