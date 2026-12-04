package br.com.conuv.foodtruck.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.conuv.foodtruck.entity.Ingrediente;

public interface IngredienteRepository extends JpaRepository<Ingrediente, Long> {

    boolean existsByNomeIgnoreCase(String nome);

}
