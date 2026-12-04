package br.com.conuv.foodtruck.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.conuv.foodtruck.entity.AlertaEstoque;

public interface AlertaEstoqueRepository
        extends JpaRepository<AlertaEstoque, Long> {

    List<AlertaEstoque> findAllByOrderByDataCriacaoDesc();

    boolean existsByIngredienteIdAndVisualizadoFalse(Long ingredienteId);
}
