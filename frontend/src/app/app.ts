import { Component } from '@angular/core';
import { DatePipe } from '@angular/common';
import { Footer } from './componentes/footer/footer';
import { Menu } from './componentes/menu/menu';
import { CartModal } from './componentes/cart-modal/cart-modal';
import { CheckoutModal } from './componentes/checkout-modal/checkout-modal';
import { Header } from './componentes/header/header';
import { ModalOverlay } from './componentes/modal-overlay/modal-overlay';
import { OrdersModal } from './componentes/orders-modal/orders-modal';
import { Estoque } from './componentes/estoque/estoque';
import { FoodTruckService } from './Service/food-truck.service';

@Component({
  selector: 'app-root',
  imports: [
    DatePipe,
    Footer,
    Menu,
    CartModal,
    CheckoutModal,
    Header,
    ModalOverlay,
    OrdersModal,
    Estoque
  ],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  telaAtiva = 'cardapio';

  constructor(public foodTruck: FoodTruckService) {}

  selecionarTela(tela: string): void {
    this.telaAtiva = tela;
  }
}
