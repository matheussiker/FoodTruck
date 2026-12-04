package br.com.conuv.foodtruck.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import br.com.conuv.foodtruck.entity.Ingrediente;

public interface IngredienteRepository extends JpaRepository<Ingrediente, Long> {

    boolean existsByNomeIgnoreCase(String nome);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Ingrediente i WHERE i.id = :id")
    Optional<Ingrediente> buscarPorIdComBloqueio(@Param("id") Long id);
}
