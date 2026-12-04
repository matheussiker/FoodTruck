package br.com.conuv.foodtruck.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.conuv.foodtruck.entity.ComposicaoProduto;

public interface ComposicaoProdutoRepository extends JpaRepository<ComposicaoProduto, Long> {

    List<ComposicaoProduto> findByProdutoId(Long produtoId);

    void deleteByProdutoId(Long produtoId);

}
