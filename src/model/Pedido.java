package model;

import repository.PedidoRepository;
import java.time.LocalDate;
import java.util.List;

/**
 * Classe de modelo para representação de um Pedido.
 */
public class Pedido {

    private int cod_pedido;
    private int id_cliente;
    private LocalDate dt_pedido;
    private LocalDate dt_entrega;
    private double vlr_total;

    public Pedido() {
    }

    public Pedido(int cod_pedido, int id_cliente, LocalDate dt_pedido, LocalDate dt_entrega, double vlr_total) {
        this.cod_pedido = cod_pedido;
        this.id_cliente = id_cliente;
        this.dt_pedido = dt_pedido;
        this.dt_entrega = dt_entrega;
        this.vlr_total = vlr_total;
    }

    public int getCod_pedido() {
        return cod_pedido;
    }

    public void setCod_pedido(int cod_pedido) {
        this.cod_pedido = cod_pedido;
    }

    public int getId_cliente() {
        return id_cliente;
    }

    public void setId_cliente(int id_cliente) {
        this.id_cliente = id_cliente;
    }

    public LocalDate getDt_pedido() {
        return dt_pedido;
    }

    public void setDt_pedido(LocalDate dt_pedido) {
        this.dt_pedido = dt_pedido;
    }

    public LocalDate getDt_entrega() {
        return dt_entrega;
    }

    public void setDt_entrega(LocalDate dt_entrega) {
        this.dt_entrega = dt_entrega;
    }

    public double getVlr_total() {
        return vlr_total;
    }

    public void setVlr_total(double vlr_total) {
        this.vlr_total = vlr_total;
    }

    // Métodos Active Record delegados para o repositório correspondente

    public void incluir() {
        PedidoRepository.getInstance().incluir(this);
    }

    public void alterar() {
        PedidoRepository.getInstance().alterar(this);
    }

    public void excluir() {
        PedidoRepository.getInstance().excluir(this.cod_pedido);
    }

    public Pedido consultar() {
        return PedidoRepository.getInstance().consultar(this.cod_pedido);
    }

    public List<Pedido> listar() {
        return PedidoRepository.getInstance().listar();
    }

    @Override
    public String toString() {
        return "Pedido " + cod_pedido + " (Cliente: " + id_cliente + ", Total: R$ " + String.format("%.2f", vlr_total) + ")";
    }
}
