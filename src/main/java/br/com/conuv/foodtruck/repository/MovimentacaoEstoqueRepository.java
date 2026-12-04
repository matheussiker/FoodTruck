package br.com.conuv.foodtruck.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.conuv.foodtruck.entity.MovimentacaoEstoque;

public interface MovimentacaoEstoqueRepository
        extends JpaRepository<MovimentacaoEstoque, Long> {

    List<MovimentacaoEstoque> findByPedidoId(Long pedidoId);

    List<MovimentacaoEstoque> findByIngredienteId(Long ingredienteId);

}
