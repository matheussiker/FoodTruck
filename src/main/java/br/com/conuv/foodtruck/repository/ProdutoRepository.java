
package br.com.conuv.foodtruck.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.conuv.foodtruck.entity.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, Long> {

}
