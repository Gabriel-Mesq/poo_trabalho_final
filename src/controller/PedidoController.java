package controller;

import model.Pedido;
import repository.PedidoRepository;
import repository.ClienteRepository;
import util.Validador;

import java.util.List;

/**
 * Controlador para a entidade Pedido (cabeçalho do pedido).
 * Gerencia a lógica de negócios e as interações com o modelo e os repositórios.
 */
public class PedidoController {

    private final PedidoRepository repo = PedidoRepository.getInstance();

    public void incluirPedido(Pedido pedido) {
        StringBuilder msgErro = new StringBuilder();
        boolean clienteExiste = ClienteRepository.getInstance().consultar(pedido.getId_cliente()) != null;
        
        if (!Validador.validarPedido(pedido, clienteExiste, msgErro)) {
            throw new IllegalArgumentException(msgErro.toString());
        }
        repo.incluir(pedido);
    }

    public void alterarPedido(Pedido pedido) {
        StringBuilder msgErro = new StringBuilder();
        boolean clienteExiste = ClienteRepository.getInstance().consultar(pedido.getId_cliente()) != null;
        
        if (!Validador.validarPedido(pedido, clienteExiste, msgErro)) {
            throw new IllegalArgumentException(msgErro.toString());
        }
        repo.alterar(pedido);
    }

    public void excluirPedido(int cod) {
        repo.excluir(cod);
    }

    public Pedido consultarPedido(int cod) {
        return repo.consultar(cod);
    }

    public List<Pedido> listarPedidos() {
        return repo.listar();
    }
}
