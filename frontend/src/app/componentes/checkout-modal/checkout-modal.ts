import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { FoodTruckService } from '../../Service/food-truck.service';

@Component({
  selector: 'app-checkout-modal',
  imports: [CommonModule, FormsModule],
  templateUrl: './checkout-modal.html',
  styleUrl: './checkout-modal.css'
})
export class CheckoutModal {
  customer = '';
  cpf = '';
  payment = 'Cartão';
  consumption = 'Local';
  salvando = false;

  constructor(public foodTruck: FoodTruckService) {}

  fechar() {
    this.foodTruck.checkoutOpen.set(false);
  }

  getTotal() {
    return this.foodTruck.getTotal();
  }

  async confirmarPedido() {
    if (!this.customer.trim()) {
      alert('Nome é obrigatório.');
      return;
    }

    if (!this.cpf.trim()) {
      alert('CPF é obrigatório.');
      return;
    }

    if (this.foodTruck.cart().length === 0) {
      alert('Seu carrinho está vazio.');
      this.fechar();
      return;
    }

    if (this.salvando) {
      return;
    }

    this.salvando = true;

    const sucesso = await this.foodTruck.finalizarPedido(
      this.customer.trim(),
      this.cpf.trim(),
      this.payment,
      this.consumption
    );

    this.salvando = false;

    if (!sucesso) {
      return;
    }

    this.customer = '';
    this.cpf = '';
    this.payment = 'Cartão';
    this.consumption = 'Local';

    this.foodTruck.checkoutOpen.set(false);

    alert('Pedido finalizado com sucesso!');
  }
}
