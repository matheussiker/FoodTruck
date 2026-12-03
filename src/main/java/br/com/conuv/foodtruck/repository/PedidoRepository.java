
package br.com.conuv.foodtruck.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import br.com.conuv.foodtruck.entity.Pedido;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

}
