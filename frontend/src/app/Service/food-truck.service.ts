
import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class FoodTruckService {

  private readonly apiUrl = '';

  products = signal<any[]>([]);
  cart = signal<any[]>([]);
  orders = signal<any[]>([]);
  cartOpen = signal(false);
  ordersOpen = signal(false);
  checkoutOpen = signal(false);
  ingredientsOpen = signal(false);
  selectedProduct = signal<any>(null);
  productFormOpen = signal(false);
  editingProduct = signal<any>(null);
  removedIngredients = signal<string[]>([]);

  constructor(private http: HttpClient) {
    this.carregarProdutos();
    this.carregarPedidos();
  }

  private converterProduto(produto: any) {
    return {
      id: produto.id,
      name: produto.nome,
      price: Number(produto.preco),
      image: produto.imagemUrl || '',
      imageKey: produto.imagem || '',
      description: produto.descricao || '',
      ingredients: produto.ingredientes || []
    };
  }

  private converterPedido(pedido: any) {
    const data = pedido.dataPedido
      ? new Date(pedido.dataPedido)
      : new Date();

    return {
      id: pedido.id,
      customer: pedido.nomeCliente || '',
      cpf: pedido.cpf || '',
      payment: pedido.formaPagamento || 'Não informado',
      consumption: pedido.tipoConsumo || 'Não informado',
      products: (pedido.itens || []).map((item: any) => ({
        id: item.produto?.id,
        name: item.produto?.nome || 'Produto',
        price: Number(item.precoUnitario || item.produto?.preco || 0),
        quantity: item.quantidade,
        removed: []
      })),
      total: Number(pedido.valorTotal || 0),
      date: data.toLocaleDateString('pt-BR'),
      time: data.toLocaleTimeString('pt-BR'),
      status: pedido.status
    };
  }

  async carregarProdutos() {
    try {
      const resposta = await firstValueFrom(
        this.http.get<any[]>(`${this.apiUrl}/produtos`)
      );

      this.products.set(resposta.map(p => this.converterProduto(p)));
    } catch (error) {
      console.error('Erro ao carregar produtos:', error);
      alert('Não foi possível carregar os produtos.');
    }
  }

  async carregarPedidos() {
    try {
      const resposta = await firstValueFrom(
        this.http.get<any[]>(`${this.apiUrl}/pedidos`)
      );

      this.orders.set(resposta.map(p => this.converterPedido(p)));
    } catch (error) {
      console.error('Erro ao carregar pedidos:', error);
    }
  }

  
  async finalizarPedido(
    nomeCliente: string,
    cpf: string,
    formaPagamento: string,
    tipoConsumo: string
  ): Promise<boolean> {
    try {
      const pedido = {
        nomeCliente,
        cpf,
        formaPagamento,
        tipoConsumo,
        itens: this.cart().map(item => ({
          quantidade: item.quantity,
          produto: {
            id: item.id
          }
        }))
      };

      await firstValueFrom(
        this.http.post(`${this.apiUrl}/pedidos`, pedido)
      );

      await this.carregarPedidos();

      this.cart.set([]);

      return true;

    } catch (error) {
      console.error('Erro ao finalizar pedido:', error);
      alert('Não foi possível finalizar o pedido. Tente novamente.');
      return false;
    }
  }

  async enviarImagem(arquivo: File): Promise<string> {
    const dados = new FormData();
    dados.append('arquivo', arquivo);

    const resposta: any = await firstValueFrom(
      this.http.post(`${this.apiUrl}/imagens`, dados)
    );

    return resposta.chave;
  }

  openNewProduct() {
    this.editingProduct.set(null);
    this.productFormOpen.set(true);
  }

  openEditProduct(product: any) {
    this.editingProduct.set(product);
    this.productFormOpen.set(true);
  }

  async saveProduct(data: any, arquivo?: File | null): Promise<boolean> {
    try {
      const editing = this.editingProduct();

      const ingredients = Array.isArray(data.ingredients)
        ? data.ingredients
        : String(data.ingredients || '')
            .split(',')
            .map((item: string) => item.trim())
            .filter(Boolean);

      let imagem = editing?.imageKey || '';

      if (arquivo) {
        imagem = await this.enviarImagem(arquivo);
      }

      const produto = {
        nome: String(data.name || '').trim(),
        descricao: String(data.description || '').trim(),
        preco: Number(data.price),
        imagem,
        ingredientes: ingredients
      };

      if (!produto.nome || !Number.isFinite(produto.preco) || produto.preco < 0) {
        alert('Informe um nome e um preço válido.');
        return false;
      }

      let resposta: any;

      if (editing) {
        resposta = await firstValueFrom(
          this.http.put(
            `${this.apiUrl}/produtos/${editing.id}`,
            produto
          )
        );
      } else {
        resposta = await firstValueFrom(
          this.http.post(`${this.apiUrl}/produtos`, produto)
        );
      }

      const produtoAtualizado = this.converterProduto(resposta);

      if (editing) {
        this.products.update(lista =>
          lista.map(p => p.id === editing.id ? produtoAtualizado : p)
        );
      } else {
        this.products.update(lista => [...lista, produtoAtualizado]);
      }

      this.cancelProductForm();
      return true;

    } catch (error) {
      console.error('Erro ao salvar produto:', error);
      alert('Não foi possível salvar o produto. Verifique a conexão com a API.');
      return false;
    }
  }

  async deleteProduct(product: any) {
    try {
      await firstValueFrom(
        this.http.delete(`${this.apiUrl}/produtos/${product.id}`)
      );

      this.products.update(lista =>
        lista.filter(p => p.id !== product.id)
      );

    } catch (error) {
      console.error('Erro ao excluir produto:', error);
      alert('Não foi possível excluir o produto.');
    }
  }

  cancelProductForm() {
    this.productFormOpen.set(false);
    this.editingProduct.set(null);
  }

  addToCart(product: any) {
    const removed = [...(product.removed || [])];
    const key = JSON.stringify(removed);

    this.cart.update(cart => {
      const index = cart.findIndex(item =>
        item.id === product.id &&
        JSON.stringify(item.removed) === key
      );

      if (index >= 0) {
        return cart.map((item, i) =>
          i === index
            ? { ...item, quantity: item.quantity + 1 }
            : item
        );
      }

      return [...cart, { ...product, quantity: 1, removed }];
    });

    product.removed = [];
  }

  increase(index: number) {
    this.cart.update(cart =>
      cart.map((item, i) =>
        i === index ? { ...item, quantity: item.quantity + 1 } : item
      )
    );
  }

  decrease(index: number) {
    this.cart.update(cart => {
      const item = cart[index];

      if (!item) return cart;

      if (item.quantity > 1) {
        return cart.map((it, i) =>
          i === index ? { ...it, quantity: it.quantity - 1 } : it
        );
      }

      return cart.filter((_, i) => i !== index);
    });
  }

  removeProduct(index: number) {
    this.cart.update(cart => cart.filter((_, i) => i !== index));
  }

  getTotal(): number {
    return this.cart().reduce(
      (total, item) => total + item.price * item.quantity, 0
    );
  }

  getCount(): number {
    return this.cart().reduce(
      (count, item) => count + item.quantity, 0
    );
  }

  openIngredients(product: any) {
    this.selectedProduct.set(product);
    this.removedIngredients.set([...(product.removed || [])]);
    this.ingredientsOpen.set(true);
  }

  toggleIngredient(ingredient: string, checked: boolean) {
    this.removedIngredients.update(list => {
      if (checked) {
        return list.includes(ingredient) ? list : [...list, ingredient];
      }

      return list.filter(item => item !== ingredient);
    });
  }

  confirmIngredients() {
    const product = this.selectedProduct();

    if (product) {
      product.removed = [...this.removedIngredients()];
    }

    this.ingredientsOpen.set(false);
  }
}
