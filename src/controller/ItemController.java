package controller;

import model.Item;
import model.Pedido;
import model.Produto;
import repository.ItemRepository;
import repository.PedidoRepository;
import repository.ProdutoRepository;
import util.Validador;

import java.util.List;

/**
 * Controlador para a entidade Item de Pedido.
 * Gerencia a lógica de negócios de inserção, alteração e exclusão de itens,
 * integrando a atualização automática de estoque e recalculo de valor total de pedidos.
 */
public class ItemController {

    private final ItemRepository itemRepo = ItemRepository.getInstance();
    private final ProdutoRepository produtoRepo = ProdutoRepository.getInstance();
    private final PedidoRepository pedidoRepo = PedidoRepository.getInstance();

    public void incluirItem(Item item) {
        // Garantir preço total correto do item
        item.setPreco_total(item.getQtde_itens() * item.getPreco_uni_item());

        StringBuilder msgErro = new StringBuilder();
        Produto produto = produtoRepo.consultar(item.getCod_produto());
        boolean produtoExiste = (produto != null);
        int estoque = produtoExiste ? produto.getQtde_produto() : 0;

        if (!Validador.validarItem(item, produtoExiste, estoque, true, 0, msgErro)) {
            throw new IllegalArgumentException(msgErro.toString());
        }

        // 1. Deduzir o estoque do produto
        produto.setQtde_produto(produto.getQtde_produto() - item.getQtde_itens());
        produtoRepo.alterar(produto);

        // 2. Incluir o item no repositório
        itemRepo.incluir(item);

        // 3. Recalcular o valor total do pedido
        recalcularTotalPedido(item.getCod_pedido());
    }

    public void alterarItem(Item item) {
        Item antigo = itemRepo.consultar(item.getCod_pedido(), item.getSeq_item());
        if (antigo == null) {
            throw new IllegalArgumentException("Item de pedido não encontrado.");
        }

        // Manter o preço unitário da inclusão original (Requisito RF18)
        item.setPreco_uni_item(antigo.getPreco_uni_item());
        item.setPreco_total(item.getQtde_itens() * item.getPreco_uni_item());

        StringBuilder msgErro = new StringBuilder();
        Produto produto = produtoRepo.consultar(item.getCod_produto());
        boolean produtoExiste = (produto != null);
        int estoque = produtoExiste ? produto.getQtde_produto() : 0;
        int qtdeAntiga = antigo.getQtde_itens();

        if (!Validador.validarItem(item, produtoExiste, estoque, false, qtdeAntiga, msgErro)) {
            throw new IllegalArgumentException(msgErro.toString());
        }

        // 1. Ajustar proporcionalmente o estoque do produto (Requisito RF18)
        int diff = item.getQtde_itens() - qtdeAntiga;
        produto.setQtde_produto(produto.getQtde_produto() - diff);
        produtoRepo.alterar(produto);

        // 2. Alterar o item no repositório
        itemRepo.alterar(item);

        // 3. Recalcular o valor total do pedido
        recalcularTotalPedido(item.getCod_pedido());
    }

    public void excluirItem(int codPedido, int seqItem) {
        Item item = itemRepo.consultar(codPedido, seqItem);
        if (item == null) {
            throw new IllegalArgumentException("Item de pedido não encontrado.");
        }

        // 1. Restaurar o estoque do produto proporcionalmente
        Produto produto = produtoRepo.consultar(item.getCod_produto());
        if (produto != null) {
            produto.setQtde_produto(produto.getQtde_produto() + item.getQtde_itens());
            produtoRepo.alterar(produto);
        }

        // 2. Remover o item do repositório
        itemRepo.excluir(codPedido, seqItem);

        // 3. Recalcular o valor total do pedido
        recalcularTotalPedido(codPedido);
    }

    public Item consultarItem(int codPedido, int seqItem) {
        return itemRepo.consultar(codPedido, seqItem);
    }

    public List<Item> listarItens() {
        return itemRepo.listar();
    }

    public List<Item> listarItensPorPedido(int codPedido) {
        return itemRepo.listarPorPedido(codPedido);
    }

    /**
     * Recalcula o valor total de um pedido específico com base na soma dos totais de seus itens,
     * e salva a alteração no repositório de pedidos.
     */
    private void recalcularTotalPedido(int codPedido) {
        Pedido pedido = pedidoRepo.consultar(codPedido);
        if (pedido != null) {
            List<Item> itens = itemRepo.listarPorPedido(codPedido);
            double novoTotal = 0.0;
            for (Item it : itens) {
                novoTotal += it.getPreco_total();
            }
            pedido.setVlr_total(novoTotal);
            pedidoRepo.alterar(pedido);
        }
    }
}
