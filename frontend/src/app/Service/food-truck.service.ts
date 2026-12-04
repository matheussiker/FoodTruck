import { Injectable, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class FoodTruckService {

  private readonly apiUrl = '';

  products = signal<any[]>([]);
  cart = signal<any[]>([]);
  orders = signal<any[]>([]);
  alertas = signal<any[]>([]);
  ingredients = signal<any[]>([]);
  composicoes = signal<any[]>([]);
  movimentacoes = signal<any[]>([]);

  alertasPendentes = computed(() =>
    this.alertas().filter(alerta => !alerta.visualizado)
  );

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
    this.carregarAlertas();
    this.carregarIngredientes();
    this.carregarMovimentacoes();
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

  async carregarAlertas() {
    try {
      const resposta = await firstValueFrom(
        this.http.get<any[]>(`${this.apiUrl}/alertas-estoque`)
      );

      this.alertas.set(resposta);
    } catch (error) {
      console.error('Erro ao carregar alertas de estoque:', error);
    }
  }

  async carregarIngredientes() {
    try {
      const resposta = await firstValueFrom(
        this.http.get<any[]>(`${this.apiUrl}/ingredientes`)
      );

      this.ingredients.set(resposta);
    } catch (error) {
      console.error('Erro ao carregar ingredientes:', error);
    }
  }

  async carregarMovimentacoes() {
    try {
      const resposta = await firstValueFrom(
        this.http.get<any[]>(`${this.apiUrl}/movimentacoes-estoque`)
      );

      const ordenadas = resposta.sort((a, b) => {
        const dataA = new Date(a.dataMovimentacao).getTime();
        const dataB = new Date(b.dataMovimentacao).getTime();

        return dataB - dataA;
      });

      this.movimentacoes.set(ordenadas);
    } catch (error) {
      console.error('Erro ao carregar movimentações do estoque:', error);
    }
  }

  async marcarAlertaVisualizado(id: number) {
    try {
      await firstValueFrom(
        this.http.put(
          `${this.apiUrl}/alertas-estoque/${id}/visualizado`,
          {}
        )
      );

      this.alertas.update(lista =>
        lista.map(alerta =>
          alerta.id === id
            ? { ...alerta, visualizado: true }
            : alerta
        )
      );
    } catch (error) {
      console.error('Erro ao atualizar alerta:', error);
      alert('Não foi possível atualizar o alerta.');
    }
  }

  async salvarIngrediente(ingrediente: any, id?: number): Promise<boolean> {
    try {
      const dados = {
        nome: String(ingrediente.nome || '').trim(),
        unidadeMedida: String(ingrediente.unidadeMedida || '').trim(),
        quantidadeDisponivel: Number(ingrediente.quantidadeDisponivel),
        estoqueMinimo: Number(ingrediente.estoqueMinimo)
      };

      if (
        !dados.nome ||
        !dados.unidadeMedida ||
        !Number.isFinite(dados.quantidadeDisponivel) ||
        !Number.isFinite(dados.estoqueMinimo) ||
        dados.quantidadeDisponivel < 0 ||
        dados.estoqueMinimo < 0
      ) {
        alert('Preencha os dados do ingrediente corretamente.');
        return false;
      }

      if (id) {
        await firstValueFrom(
          this.http.put(`${this.apiUrl}/ingredientes/${id}`, dados)
        );
      } else {
        await firstValueFrom(
          this.http.post(`${this.apiUrl}/ingredientes`, dados)
        );
      }

      await this.carregarIngredientes();
      await this.carregarAlertas();

      return true;
    } catch (error) {
      console.error('Erro ao salvar ingrediente:', error);
      alert('Não foi possível salvar o ingrediente. Verifique se o nome já existe.');
      return false;
    }
  }

  async excluirIngrediente(id: number) {
    if (!confirm('Deseja realmente excluir este ingrediente?')) {
      return;
    }

    try {
      await firstValueFrom(
        this.http.delete(`${this.apiUrl}/ingredientes/${id}`)
      );

      await this.carregarIngredientes();
    } catch (error) {
      console.error('Erro ao excluir ingrediente:', error);
      alert('Não foi possível excluir. Verifique se ele está associado a algum produto.');
    }
  }

  async carregarComposicao(produtoId: number) {
    try {
      const resposta = await firstValueFrom(
        this.http.get<any[]>(
          `${this.apiUrl}/produtos/${produtoId}/composicao`
        )
      );

      this.composicoes.set(resposta);
    } catch (error) {
      console.error('Erro ao carregar composição:', error);
      this.composicoes.set([]);
      alert('Não foi possível carregar a composição deste produto.');
    }
  }

  async adicionarComposicao(
    produtoId: number,
    ingredienteId: number,
    quantidadeUtilizada: number
  ): Promise<boolean> {
    try {
      if (
        !ingredienteId ||
        !Number.isFinite(quantidadeUtilizada) ||
        quantidadeUtilizada <= 0
      ) {
        alert('Selecione um ingrediente e informe uma quantidade válida.');
        return false;
      }

      const params = {
        ingredienteId: String(ingredienteId),
        quantidadeUtilizada: String(quantidadeUtilizada)
      };

      await firstValueFrom(
        this.http.post(
          `${this.apiUrl}/produtos/${produtoId}/composicao`,
          null,
          { params }
        )
      );

      await this.carregarComposicao(produtoId);
      return true;
    } catch (error) {
      console.error('Erro ao adicionar composição:', error);
      alert('Não foi possível adicionar este ingrediente à composição.');
      return false;
    }
  }

  async removerComposicao(produtoId: number, composicaoId: number) {
    if (!confirm('Deseja remover este ingrediente da composição?')) {
      return;
    }

    try {
      await firstValueFrom(
        this.http.delete(
          `${this.apiUrl}/produtos/${produtoId}/composicao/${composicaoId}`
        )
      );

      await this.carregarComposicao(produtoId);
    } catch (error) {
      console.error('Erro ao remover composição:', error);
      alert('Não foi possível remover este ingrediente.');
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
          },
          ingredientesRemovidos: item.removed || []
        }))
      };

      await firstValueFrom(
        this.http.post(`${this.apiUrl}/pedidos`, pedido)
      );

      await this.carregarPedidos();
      await this.carregarAlertas();
      await this.carregarIngredientes();
      await this.carregarMovimentacoes();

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
