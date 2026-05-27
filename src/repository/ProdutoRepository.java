package repository;

import model.Produto;
import util.ArquivoUtil;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Repositório responsável pelo gerenciamento e persistência dos dados de Produtos.
 * Implementa o padrão Singleton e lazy loading para carregamento dos arquivos CSV.
 */
public class ProdutoRepository {

    private static ProdutoRepository instance;
    private static final String CSV_FILE = "produtos.csv";

    private final Map<Integer, Produto> cache = new LinkedHashMap<>();
    private boolean carregado = false;

    private ProdutoRepository() {
    }

    public static synchronized ProdutoRepository getInstance() {
        if (instance == null) {
            instance = new ProdutoRepository();
        }
        return instance;
    }

    private synchronized void garantirCarregamento() {
        if (!carregado) {
            carregarDoCSV();
            carregado = true;
        }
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
                if (campos.length >= 4) {
                    int cod = Integer.parseInt(campos[0].trim());
                    String nome = campos[1].trim();
                    double preco = Double.parseDouble(campos[2].trim());
                    int qtde = Integer.parseInt(campos[3].trim());
                    Produto produto = new Produto(cod, nome, preco, qtde);
                    cache.put(cod, produto);
                }
            } catch (Exception e) {
                System.err.println("Erro ao processar linha do CSV de produtos: " + linha + " - " + e.getMessage());
            }
        }
    }

    /**
     * Grava os dados da memória de volta no arquivo CSV.
     */
    private synchronized void salvarNoCSV() {
        StringBuilder sb = new StringBuilder();
        for (Produto produto : cache.values()) {
            sb.append(produto.getCod_produto())
              .append(";")
              .append(produto.getNome())
              .append(";")
              .append(produto.getPreco())
              .append(";")
              .append(produto.getQtde_produto())
              .append("\n");
        }
        ArquivoUtil.salvarDados(sb.toString(), CSV_FILE);
    }

    /**
     * Inclui um novo produto no repositório.
     */
    public synchronized void incluir(Produto produto) {
        garantirCarregamento();
        if (cache.containsKey(produto.getCod_produto())) {
            throw new IllegalArgumentException("Produto com código " + produto.getCod_produto() + " já existe.");
        }
        cache.put(produto.getCod_produto(), produto);
        salvarNoCSV();
    }

    /**
     * Altera um produto existente.
     */
    public synchronized void alterar(Produto produto) {
        garantirCarregamento();
        if (!cache.containsKey(produto.getCod_produto())) {
            throw new IllegalArgumentException("Produto com código " + produto.getCod_produto() + " não encontrado.");
        }
        cache.put(produto.getCod_produto(), produto);
        salvarNoCSV();
    }

    /**
     * Exclui um produto pelo código.
     */
    public synchronized void excluir(int cod) {
        garantirCarregamento();
        if (!cache.containsKey(cod)) {
            throw new IllegalArgumentException("Produto com código " + cod + " não encontrado.");
        }
        cache.remove(cod);
        salvarNoCSV();
    }

    /**
     * Consulta um produto pelo código.
     */
    public synchronized Produto consultar(int cod) {
        garantirCarregamento();
        return cache.get(cod);
    }

    /**
     * Retorna a lista de todos os produtos.
     */
    public synchronized List<Produto> listar() {
        garantirCarregamento();
        return new ArrayList<>(cache.values());
    }
}
