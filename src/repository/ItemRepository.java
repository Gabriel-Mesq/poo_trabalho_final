package repository;

import model.Item;
import util.ArquivoUtil;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositório responsável pelo gerenciamento e persistência dos dados de Itens de Pedido.
 * Implementa o padrão Singleton, gerenciamento de chaves compostas e carregamento sob demanda.
 */
public class ItemRepository {

    private static ItemRepository instance;
    private static final String CSV_FILE = "itens.csv";

    // Chave no cache é a combinação "cod_pedido;seq_item" para unicidade.
    private final Map<String, Item> cache = new LinkedHashMap<>();
    private boolean carregado = false;

    private ItemRepository() {
    }

    public static synchronized ItemRepository getInstance() {
        if (instance == null) {
            instance = new ItemRepository();
        }
        return instance;
    }

    private synchronized void garantirCarregamento() {
        if (!carregado) {
            carregarDoCSV();
            carregado = true;
        }
    }

    private String gerarChave(int codPedido, int seqItem) {
        return codPedido + ";" + seqItem;
    }

    /**
     * Carrega os dados do arquivo CSV para a memória.
     */
    private void carregarDoCSV() {
        cache.clear();
        String conteudo = ArquivoUtil.carregarDados(CSV_FILE);
        if (conteudo == null || conteudo.trim().isEmpty()) {
            return;
        }

        String[] linhas = conteudo.split("\n");
        for (String linha : linhas) {
            if (linha.trim().isEmpty()) {
                continue;
            }
            try {
                String[] campos = linha.split(";");
                if (campos.length >= 6) {
                    int codPedido = Integer.parseInt(campos[0].trim());
                    int seqItem = Integer.parseInt(campos[1].trim());
                    int codProduto = Integer.parseInt(campos[2].trim());
                    int qtdeItens = Integer.parseInt(campos[3].trim());
                    double precoUni = Double.parseDouble(campos[4].trim());
                    double precoTotal = Double.parseDouble(campos[5].trim());

                    Item item = new Item(codPedido, seqItem, codProduto, qtdeItens, precoUni, precoTotal);
                    cache.put(gerarChave(codPedido, seqItem), item);
                }
            } catch (Exception e) {
                System.err.println("Erro ao processar linha do CSV de itens: " + linha + " - " + e.getMessage());
            }
        }
    }

    /**
     * Grava os dados da memória de volta no arquivo CSV.
     */
    private synchronized void salvarNoCSV() {
        StringBuilder sb = new StringBuilder();
        for (Item item : cache.values()) {
            sb.append(item.getCod_pedido())
              .append(";")
              .append(item.getSeq_item())
              .append(";")
              .append(item.getCod_produto())
              .append(";")
              .append(item.getQtde_itens())
              .append(";")
              .append(item.getPreco_uni_item())
              .append(";")
              .append(item.getPreco_total())
              .append("\n");
        }
        ArquivoUtil.salvarDados(sb.toString(), CSV_FILE);
    }

    /**
     * Inclui um novo item no repositório.
     */
    public synchronized void incluir(Item item) {
        garantirCarregamento();
        String chave = gerarChave(item.getCod_pedido(), item.getSeq_item());
        if (cache.containsKey(chave)) {
            throw new IllegalArgumentException("Item com Pedido " + item.getCod_pedido() + " e Sequencial " + item.getSeq_item() + " já existe.");
        }
        cache.put(chave, item);
        salvarNoCSV();
    }

    /**
     * Altera um item existente.
     */
    public synchronized void alterar(Item item) {
        garantirCarregamento();
        String chave = gerarChave(item.getCod_pedido(), item.getSeq_item());
        if (!cache.containsKey(chave)) {
            throw new IllegalArgumentException("Item com Pedido " + item.getCod_pedido() + " e Sequencial " + item.getSeq_item() + " não encontrado.");
        }
        cache.put(chave, item);
        salvarNoCSV();
    }

    /**
     * Exclui um item pela chave composta (cod_pedido, seq_item).
     */
    public synchronized void excluir(int codPedido, int seqItem) {
        garantirCarregamento();
        String chave = gerarChave(codPedido, seqItem);
        if (!cache.containsKey(chave)) {
            throw new IllegalArgumentException("Item com Pedido " + codPedido + " e Sequencial " + seqItem + " não encontrado.");
        }
        cache.remove(chave);
        salvarNoCSV();
    }

    /**
     * Consulta um item pela chave composta.
     */
    public synchronized Item consultar(int codPedido, int seqItem) {
        garantirCarregamento();
        return cache.get(gerarChave(codPedido, seqItem));
    }

    /**
     * Retorna a lista de todos os itens de pedidos.
     */
    public synchronized List<Item> listar() {
        garantirCarregamento();
        return new ArrayList<>(cache.values());
    }

    /**
     * Retorna todos os itens vinculados a um pedido específico.
     */
    public synchronized List<Item> listarPorPedido(int codPedido) {
        garantirCarregamento();
        List<Item> filtrados = new ArrayList<>();
        for (Item item : cache.values()) {
            if (item.getCod_pedido() == codPedido) {
                filtrados.add(item);
            }
        }
        return filtrados;
    }
}
