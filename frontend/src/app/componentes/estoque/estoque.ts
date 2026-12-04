import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { FoodTruckService } from '../../Service/food-truck.service';

@Component({
  selector: 'app-estoque',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './estoque.html',
  styleUrl: './estoque.css'
})
export class Estoque {
  abaAtiva = 'ingredientes';
  ingredienteEditando: number | null = null;

  ingrediente = {
    nome: '',
    unidadeMedida: 'UN',
    quantidadeDisponivel: 0,
    estoqueMinimo: 0
  };

  produtoSelecionadoId: number | null = null;
  ingredienteSelecionadoId: number | null = null;
  quantidadeUtilizada = 1;

  constructor(public foodTruck: FoodTruckService) {}

  get quantidadeEstoqueBaixo(): number {
    return this.foodTruck.ingredients().filter(
      ingrediente =>
        Number(ingrediente.quantidadeDisponivel) <=
        Number(ingrediente.estoqueMinimo)
    ).length;
  }

  get quantidadeMovimentacoes(): number {
    return this.foodTruck.movimentacoes().length;
  }

  get quantidadeSaidas(): number {
    return this.foodTruck.movimentacoes().filter(
      movimentacao => movimentacao.tipo === 'SAIDA'
    ).length;
  }

  get quantidadeEstornos(): number {
    return this.foodTruck.movimentacoes().filter(
      movimentacao => movimentacao.tipo === 'ESTORNO'
    ).length;
  }

  estaComEstoqueBaixo(ingrediente: any): boolean {
    return Number(ingrediente.quantidadeDisponivel) <=
      Number(ingrediente.estoqueMinimo);
  }

  formatarData(data: string): string {
    if (!data) {
      return 'Data não informada';
    }

    return new Date(data).toLocaleString('pt-BR');
  }

  novoIngrediente(): void {
    this.ingredienteEditando = null;

    this.ingrediente = {
      nome: '',
      unidadeMedida: 'UN',
      quantidadeDisponivel: 0,
      estoqueMinimo: 0
    };
  }

  editarIngrediente(ingrediente: any): void {
    this.ingredienteEditando = ingrediente.id;

    this.ingrediente = {
      nome: ingrediente.nome,
      unidadeMedida: ingrediente.unidadeMedida,
      quantidadeDisponivel: Number(ingrediente.quantidadeDisponivel),
      estoqueMinimo: Number(ingrediente.estoqueMinimo)
    };
  }

  async salvarIngrediente(): Promise<void> {
    if (!this.ingrediente.nome.trim()) {
      alert('Informe o nome do ingrediente.');
      return;
    }

    try {
      const resultado = await this.foodTruck.salvarIngrediente(
        { ...this.ingrediente },
        this.ingredienteEditando ?? undefined
      );

      if (resultado) {
        alert('Ingrediente salvo com sucesso!');
        this.novoIngrediente();
      } else {
        alert('Não foi possível salvar o ingrediente.');
      }
    } catch (erro: unknown) {
      console.error('Erro ao salvar ingrediente:', erro);
      alert('Não foi possível salvar o ingrediente.');
    }
  }

  async excluirIngrediente(id: number): Promise<void> {
    await this.foodTruck.excluirIngrediente(id);
  }

  async selecionarProduto(id: string | number): Promise<void> {
    this.produtoSelecionadoId = id ? Number(id) : null;

    this.foodTruck.composicoes.set([]);

    if (this.produtoSelecionadoId) {
      await this.foodTruck.carregarComposicao(
        this.produtoSelecionadoId
      );
    }
  }

  async adicionarIngredienteComposicao(): Promise<void> {
    if (!this.produtoSelecionadoId || !this.ingredienteSelecionadoId) {
      alert('Selecione um produto e um ingrediente.');
      return;
    }

    if (this.quantidadeUtilizada <= 0) {
      alert('Informe uma quantidade válida.');
      return;
    }

    try {
      const resultado = await this.foodTruck.adicionarComposicao(
        this.produtoSelecionadoId,
        this.ingredienteSelecionadoId,
        this.quantidadeUtilizada
      );

      if (resultado) {
        this.ingredienteSelecionadoId = null;
        this.quantidadeUtilizada = 1;
      }
    } catch (erro: unknown) {
      console.error('Erro ao adicionar composição:', erro);
      alert('Não foi possível adicionar o ingrediente à composição.');
    }
  }

  async removerIngredienteComposicao(
    composicaoId: number
  ): Promise<void> {
    if (this.produtoSelecionadoId) {
      await this.foodTruck.removerComposicao(
        this.produtoSelecionadoId,
        composicaoId
      );
    }
  }

  async atualizarMovimentacoes(): Promise<void> {
    await this.foodTruck.carregarMovimentacoes();
  }
}
