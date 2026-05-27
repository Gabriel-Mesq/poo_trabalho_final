import controller.ClienteController;
import controller.ItemController;
import controller.PedidoController;
import controller.ProdutoController;
import view.ClienteView;
import view.ItemView;
import view.PedidoView;
import view.ProdutoView;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

/**
 * Ponto de entrada principal para o Sistema de Gerenciamento de Pedidos (SGP).
 * Configura o Look and Feel Nimbus, a janela principal (JFrame) com JTabbedPane responsivo,
 * barra de menus interativa e sincronização entre abas.
 */
public class Main extends JFrame {

    private JTabbedPane tabbedPane;

    public Main() {
        super("Sistema de Gerenciamento de Pedidos (SGP)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null); // Centraliza na tela

        inicializarInterface();
    }

    private void inicializarInterface() {
        // Inicializar controladores
        ClienteController clienteController = new ClienteController();
        ProdutoController produtoController = new ProdutoController();
        PedidoController pedidoController = new PedidoController();
        ItemController itemController = new ItemController();

        // JTabbedPane moderno
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Inicializar as views (passando índices para navegação mútua)
        ClienteView clienteView = new ClienteView(clienteController, tabbedPane, 0);
        ProdutoView produtoView = new ProdutoView(produtoController, tabbedPane, 1);
        PedidoView pedidoView = new PedidoView(pedidoController, tabbedPane, 2, 3);
        ItemView itemView = new ItemView(itemController, tabbedPane, 3);

        // Adicionar painéis nas abas
        tabbedPane.addTab("Clientes", new ImageIcon(), clienteView, "Gerenciamento de Clientes");
        tabbedPane.addTab("Produtos", new ImageIcon(), produtoView, "Gerenciamento de Produtos");
        tabbedPane.addTab("Pedidos", new ImageIcon(), pedidoView, "Gerenciamento de Pedidos (Cabeçalhos)");
        tabbedPane.addTab("Itens de Pedido", new ImageIcon(), itemView, "Gerenciamento de Itens");

        // Adicionar Listener de troca de abas para manter dados perfeitamente sincronizados
        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            switch (selectedIndex) {
                case 2:
                    // Atualiza a JComboBox de clientes na tela de Pedido ao focar nela
                    pedidoView.atualizarClientes();
                    pedidoView.carregarTabela();
                    break;
                case 3:
                    // Atualiza as JComboBoxes de Pedido e Produto na tela de Item ao focar nela
                    itemView.atualizarDropdowns();
                    itemView.carregarTabela();
                    break;
                default:
                    break;
            }
        });

        // Configurar Barra de Menus
        setJMenuBar(criarBarraMenus());

        // Layout Principal
        setLayout(new BorderLayout());
        add(tabbedPane, BorderLayout.CENTER);

        // Barra de status inferior elegante
        JPanel pnlStatus = new JPanel(new BorderLayout());
        pnlStatus.setPreferredSize(new Dimension(getWidth(), 25));
        pnlStatus.setBackground(new Color(245, 245, 245));
        pnlStatus.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)));

        JLabel lblStatus = new JLabel(" Sistema Inicializado. Pronto para uso. ");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblStatus.setForeground(Color.GRAY);
        pnlStatus.add(lblStatus, BorderLayout.WEST);

        JLabel lblVersion = new JLabel("Versão 1.0 (Java 11+)  ");
        lblVersion.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblVersion.setForeground(Color.GRAY);
        pnlStatus.add(lblVersion, BorderLayout.EAST);

        add(pnlStatus, BorderLayout.SOUTH);
    }

    private JMenuBar criarBarraMenus() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        // Menu Arquivo
        JMenu menuArquivo = new JMenu("Arquivo");
        menuArquivo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        menuArquivo.setMnemonic(KeyEvent.VK_A);

        JMenuItem itemSair = new JMenuItem("Sair");
        itemSair.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        itemSair.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_F4, ActionEvent.ALT_MASK));
        itemSair.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, 
                    "Deseja realmente sair do sistema?", "Sair do SGP", 
                    JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        menuArquivo.add(itemSair);

        // Menu Cadastros (Navegação rápida)
        JMenu menuCadastros = new JMenu("Navegar");
        menuCadastros.setFont(new Font("Segoe UI", Font.BOLD, 12));
        menuCadastros.setMnemonic(KeyEvent.VK_N);

        JMenuItem mniClientes = new JMenuItem("Clientes");
        mniClientes.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        mniClientes.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_1, ActionEvent.ALT_MASK));
        mniClientes.addActionListener(e -> tabbedPane.setSelectedIndex(0));

        JMenuItem mniProdutos = new JMenuItem("Produtos");
        mniProdutos.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        mniProdutos.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_2, ActionEvent.ALT_MASK));
        mniProdutos.addActionListener(e -> tabbedPane.setSelectedIndex(1));

        JMenuItem mniPedidos = new JMenuItem("Pedidos");
        mniPedidos.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        mniPedidos.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_3, ActionEvent.ALT_MASK));
        mniPedidos.addActionListener(e -> tabbedPane.setSelectedIndex(2));

        JMenuItem mniItens = new JMenuItem("Itens de Pedido");
        mniItens.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        mniItens.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_4, ActionEvent.ALT_MASK));
        mniItens.addActionListener(e -> tabbedPane.setSelectedIndex(3));

        menuCadastros.add(mniClientes);
        menuCadastros.add(mniProdutos);
        menuCadastros.add(mniPedidos);
        menuCadastros.add(mniItens);

        menuBar.add(menuArquivo);
        menuBar.add(menuCadastros);

        return menuBar;
    }

    public static void main(String[] args) {
        // Configurar Look & Feel Nimbus para um design moderno e elegante
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    
                    // Customizar propriedades globais do Nimbus para visual ainda mais premium
                    UIManager.put("nimbusBase", new Color(26, 115, 232));       // Azul Corporativo
                    UIManager.put("nimbusBlueGrey", new Color(245, 245, 245)); // Fundos de botões e cabeçalhos
                    UIManager.put("control", new Color(255, 255, 255));        // Fundos de painéis padrão
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Não foi possível carregar o tema Nimbus. Utilizando padrão do sistema.");
        }

        // Executar a aplicação Swing na Event Dispatch Thread (EDT)
        SwingUtilities.invokeLater(() -> {
            Main app = new Main();
            app.setVisible(true);
        });
    }
}
