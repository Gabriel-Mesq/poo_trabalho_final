package model;

import repository.ItemRepository;
import java.util.List;

/**
 * Classe de modelo para representação de um Item de Pedido.
 */
public class Item {

    private int cod_pedido;
    private int seq_item;
    private int cod_produto;
    private int qtde_itens;
    private double preco_uni_item;
    private double preco_total;

    public Item() {
    }

    public Item(int cod_pedido, int seq_item, int cod_produto, int qtde_itens, double preco_uni_item, double preco_total) {
        this.cod_pedido = cod_pedido;
        this.seq_item = seq_item;
        this.cod_produto = cod_produto;
        this.qtde_itens = qtde_itens;
        this.preco_uni_item = preco_uni_item;
        this.preco_total = preco_total;
    }

    public int getCod_pedido() {
        return cod_pedido;
    }

    public void setCod_pedido(int cod_pedido) {
        this.cod_pedido = cod_pedido;
    }

    public int getSeq_item() {
        return seq_item;
    }

    public void setSeq_item(int seq_item) {
        this.seq_item = seq_item;
    }

    public int getCod_produto() {
        return cod_produto;
    }

    public void setCod_produto(int cod_produto) {
        this.cod_produto = cod_produto;
    }

    public int getQtde_itens() {
        return qtde_itens;
    }

    public void setQtde_itens(int qtde_itens) {
        this.qtde_itens = qtde_itens;
    }

    public double getPreco_uni_item() {
        return preco_uni_item;
    }

    public void setPreco_uni_item(double preco_uni_item) {
        this.preco_uni_item = preco_uni_item;
    }

    public double getPreco_total() {
        return preco_total;
    }

    public void setPreco_total(double preco_total) {
        this.preco_total = preco_total;
    }

    // Métodos Active Record delegados para o repositório correspondente

    public void incluir() {
        ItemRepository.getInstance().incluir(this);
    }

    public void alterar() {
        ItemRepository.getInstance().alterar(this);
    }

    public void excluir() {
        ItemRepository.getInstance().excluir(this.cod_pedido, this.seq_item);
    }

    public Item consultar() {
        return ItemRepository.getInstance().consultar(this.cod_pedido, this.seq_item);
    }

    public List<Item> listar() {
        return ItemRepository.getInstance().listar();
    }

    @Override
    public String toString() {
        return "Item " + seq_item + " (Pedido: " + cod_pedido + ", Produto: " + cod_produto + ", Qtd: " + qtde_itens + ", Preço: R$ " + String.format("%.2f", preco_total) + ")";
    }
}
