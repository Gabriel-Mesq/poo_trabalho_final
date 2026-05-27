package view;

import controller.ClienteController;
import model.Cliente;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.util.List;

/**
 * Painel de visão para gerenciamento de Clientes.
 */
public class ClienteView extends JPanel {

    private final ClienteController controller;
    private final JTabbedPane parentTabbedPane;
    private final int tabIndex;

    // Componentes de Input
    private JTextField txtId;
    private JTextField txtNome;
    private JTextField txtBusca;

    // Tabelas e Modelos
    private JTable tblClientes;
    private DefaultTableModel tableModel;

    // Botões
    private JButton btnNovo;
    private JButton btnSalvar;
    private JButton btnExcluir;
    private JButton btnLimpar;
    private JButton btnConsultar;

    // Bordas de estilo
    private final Border bordaPadrao = BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
    );
    private final Border bordaFoco = BorderFactory.createCompoundBorder(
            new LineBorder(new Color(26, 115, 232), 1), // Azul corporativo
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
    );
    private final Border bordaErro = BorderFactory.createCompoundBorder(
            new LineBorder(new Color(217, 83, 79), 2), // Vermelho erro
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
    );

    public ClienteView(ClienteController controller, JTabbedPane parentTabbedPane, int tabIndex) {
        this.controller = controller;
        this.parentTabbedPane = parentTabbedPane;
        this.tabIndex = tabIndex;
        
        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(Color.WHITE);

        inicializarComponentes();
        registrarAtalhosTeclado();
        limparFormulario();
        carregarTabela();
    }

    private void inicializarComponentes() {
        // Painel Esquerdo: Formulário
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(Color.WHITE);
        pnlForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                        " Cadastro de Cliente ",
                        0, 0,
                        new Font("Segoe UI", Font.BOLD, 14),
                        new Color(50, 50, 50)
                ),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Label ID
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0;
        JLabel lblId = new JLabel("Código (ID):");
        lblId.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlForm.add(lblId, gbc);

        // Campo ID
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weightx = 1;
        txtId = new JTextField();
        txtId.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtId.setBorder(bordaPadrao);
        pnlForm.add(txtId, gbc);

        // Label Nome
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0;
        JLabel lblNome = new JLabel("Nome Completo *:");
        lblNome.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlForm.add(lblNome, gbc);

        // Campo Nome
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.weightx = 1;
        txtNome = new JTextField();
        txtNome.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtNome.setBorder(bordaErro); // Inicialmente em destaque de erro (obrigatório)
        pnlForm.add(txtNome, gbc);

        // Painel de Botões do Formulário
        JPanel pnlBotoesForm = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        pnlBotoesForm.setBackground(Color.WHITE);

        btnNovo = criarBotaoModerno("Novo", new Color(240, 240, 240), Color.DARK_GRAY);
        btnSalvar = criarBotaoModerno("Salvar", new Color(26, 115, 232), Color.WHITE);
        btnLimpar = criarBotaoModerno("Limpar", new Color(220, 220, 220), Color.DARK_GRAY);

        pnlBotoesForm.add(btnNovo);
        pnlBotoesForm.add(btnLimpar);
        pnlBotoesForm.add(btnSalvar);

        gbc.gridx = 0; gbc.gridy = 2;
        gbc.gridwidth = 2;
        pnlForm.add(pnlBotoesForm, gbc);

        // Painel Direito/Central: Listagem e Pesquisa
        JPanel pnlListagem = new JPanel(new BorderLayout(10, 10));
        pnlListagem.setBackground(Color.WHITE);

        // Barra de busca
        JPanel pnlBusca = new JPanel(new BorderLayout(10, 10));
        pnlBusca.setBackground(Color.WHITE);
        pnlBusca.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        JLabel lblBusca = new JLabel("Buscar por Nome/ID:");
        lblBusca.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlBusca.add(lblBusca, BorderLayout.WEST);

        txtBusca = new JTextField();
        txtBusca.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtBusca.setBorder(bordaPadrao);
        pnlBusca.add(txtBusca, BorderLayout.CENTER);

        JPanel pnlBotoesBusca = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        pnlBotoesBusca.setBackground(Color.WHITE);
        btnConsultar = criarBotaoModerno("Buscar", new Color(240, 240, 240), Color.DARK_GRAY);
        btnExcluir = criarBotaoModerno("Excluir", new Color(217, 83, 79), Color.WHITE);
        pnlBotoesBusca.add(btnConsultar);
        pnlBotoesBusca.add(btnExcluir);

        pnlBusca.add(pnlBotoesBusca, BorderLayout.EAST);
        pnlListagem.add(pnlBusca, BorderLayout.NORTH);

        // Tabela Estilizada
        tableModel = new DefaultTableModel(new Object[]{"ID", "Nome Completo"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblClientes = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component comp = super.prepareRenderer(renderer, row, column);
                // Alternar cores das linhas para melhor legibilidade
                if (!isRowSelected(row)) {
                    comp.setBackground(row % 2 == 0 ? new Color(250, 250, 250) : Color.WHITE);
                } else {
                    comp.setBackground(new Color(225, 238, 254)); // Azul suave para seleção
                    comp.setForeground(Color.BLACK);
                }
                return comp;
            }
        };

        tblClientes.setRowHeight(28);
        tblClientes.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblClientes.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblClientes.getTableHeader().setBackground(new Color(240, 240, 240));
        tblClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblClientes.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollTabela = new JScrollPane(tblClientes);
        scrollTabela.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        pnlListagem.add(scrollTabela, BorderLayout.CENTER);

        // Divisor principal responsivo
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pnlForm, pnlListagem);
        splitPane.setDividerLocation(360);
        splitPane.setBorder(null);
        splitPane.setBackground(Color.WHITE);

        add(splitPane, BorderLayout.CENTER);

        // Configurar Ações de Listeners de Botões
        btnNovo.addActionListener(e -> sugerirProximoId());
        btnLimpar.addActionListener(e -> limparFormulario());
        btnSalvar.addActionListener(e -> salvarCliente());
        btnExcluir.addActionListener(e -> excluirClienteSelecionado());
        btnConsultar.addActionListener(e -> filtrarClientes());

        txtBusca.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filtrarClientes(); }
            public void removeUpdate(DocumentEvent e) { filtrarClientes(); }
            public void changedUpdate(DocumentEvent e) { filtrarClientes(); }
        });

        tblClientes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblClientes.getSelectedRow() != -1) {
                carregarClienteSelecionado();
            }
        });

        // Configurar efeitos de foco e validações em tempo real após todos os campos serem criados
        adicionarListenersValidacao();
    }

    private void adicionarListenersValidacao() {
        // Validação em tempo real do campo Nome
        txtNome.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { validarNome(); }
            public void removeUpdate(DocumentEvent e) { validarNome(); }
            public void changedUpdate(DocumentEvent e) { validarNome(); }
        });

        FocusListener fl = new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                JTextField source = (JTextField) e.getSource();
                if (source == txtNome) {
                    if (txtNome.getText().trim().isEmpty()) {
                        txtNome.setBorder(bordaErro);
                    } else {
                        txtNome.setBorder(bordaFoco);
                    }
                } else {
                    source.setBorder(bordaFoco);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                JTextField source = (JTextField) e.getSource();
                if (source == txtNome) {
                    validarNome();
                } else {
                    source.setBorder(bordaPadrao);
                }
            }
        };

        txtId.addFocusListener(fl);
        txtNome.addFocusListener(fl);
        txtBusca.addFocusListener(fl);
    }

    private void validarNome() {
        if (txtNome.getText().trim().isEmpty()) {
            txtNome.setBorder(bordaErro);
        } else {
            // Se focado, usa borda azul, senão a padrão cinza
            if (txtNome.isFocusOwner()) {
                txtNome.setBorder(bordaFoco);
            } else {
                txtNome.setBorder(bordaPadrao);
            }
        }
    }

    private void registrarAtalhosTeclado() {
        // Atalho Ctrl+N para Novo
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("control N"), "atalhoNovo");
        getActionMap().put("atalhoNovo", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                sugerirProximoId();
            }
        });

        // Atalho Ctrl+S para Salvar
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("control S"), "atalhoSalvar");
        getActionMap().put("atalhoSalvar", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                salvarCliente();
            }
        });

        // Atalho Ctrl+F para Pesquisar
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke("control F"), "atalhoFocoBusca");
        getActionMap().put("atalhoFocoBusca", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                txtBusca.requestFocusInWindow();
            }
        });
    }

    private JButton criarBotaoModerno(String texto, Color bg, Color fg) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.darker(), 1),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)
        ));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover Effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(bg.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bg);
            }
        });
        return btn;
    }

    // Métodos de Ação da View

    private void carregarTabela() {
        List<Cliente> clientes = controller.listarClientes();
        exibirListaClientes(clientes);
    }

    private void sugerirProximoId() {
        limparFormulario();
        List<Cliente> clientes = controller.listarClientes();
        int maxId = 0;
        for (Cliente c : clientes) {
            if (c.getId_cliente() > maxId) {
                maxId = c.getId_cliente();
            }
        }
        txtId.setText(String.valueOf(maxId + 1));
        txtId.setEditable(false); // Impedir alteração de id sugerido
        txtNome.requestFocusInWindow();
    }

    private void limparFormulario() {
        txtId.setText("");
        txtId.setEditable(true);
        txtNome.setText("");
        txtNome.setBorder(bordaErro);
        tblClientes.clearSelection();
    }

    private void carregarClienteSelecionado() {
        int r = tblClientes.getSelectedRow();
        if (r != -1) {
            int id = (int) tblClientes.getValueAt(r, 0);
            Cliente c = controller.consultarCliente(id);
            if (c != null) {
                exibirCliente(c);
            }
        }
    }

    private void salvarCliente() {
        try {
            Cliente c = coletarDadosCliente();
            if (c == null) return;

            // Se o campo de ID estava editável, significa que é uma inclusão nova
            // (seja digitado ou sugerido).
            boolean isInclusao = txtId.isEditable() || (controller.consultarCliente(c.getId_cliente()) == null);

            if (isInclusao) {
                controller.incluirCliente(c);
            } else {
                controller.alterarCliente(c);
            }

            JOptionPane.showMessageDialog(this, "Cliente gravado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limparFormulario();
            carregarTabela();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "O ID do cliente deve ser um número válido.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            txtId.setBorder(bordaErro);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirClienteSelecionado() {
        int r = tblClientes.getSelectedRow();
        if (r == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um cliente na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = (int) tblClientes.getValueAt(r, 0);
        String nome = (String) tblClientes.getValueAt(r, 1);

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Tem certeza que deseja excluir o cliente " + nome + "?", 
                "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                controller.excluirCliente(id);
                JOptionPane.showMessageDialog(this, "Cliente excluído com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                limparFormulario();
                carregarTabela();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Erro de Integridade", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void filtrarClientes() {
        String busca = txtBusca.getText().trim().toLowerCase();
        List<Cliente> todos = controller.listarClientes();
        if (busca.isEmpty()) {
            exibirListaClientes(todos);
            return;
        }

        tableModel.setRowCount(0);
        for (Cliente c : todos) {
            if (String.valueOf(c.getId_cliente()).contains(busca) || c.getNome().toLowerCase().contains(busca)) {
                tableModel.addRow(new Object[]{c.getId_cliente(), c.getNome()});
            }
        }
    }

    // Métodos Obrigatórios do Diagrama de Classes UML (View)

    /**
     * Exibe o painel de clientes na interface principal.
     */
    public void exibirMenu() {
        parentTabbedPane.setSelectedIndex(tabIndex);
    }

    /**
     * Coleta os dados dos campos de entrada e retorna um objeto Cliente.
     */
    public Cliente coletarDadosCliente() {
        String idStr = txtId.getText().trim();
        String nome = txtNome.getText().trim();

        if (idStr.isEmpty()) {
            txtId.setBorder(bordaErro);
            JOptionPane.showMessageDialog(this, "O ID do cliente é obrigatório.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        if (nome.isEmpty()) {
            txtNome.setBorder(bordaErro);
            JOptionPane.showMessageDialog(this, "O nome do cliente é obrigatório.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        int id = Integer.parseInt(idStr);
        return new Cliente(id, nome);
    }

    /**
     * Preenche os campos do formulário com as informações do cliente fornecido.
     */
    public void exibirCliente(Cliente cliente) {
        if (cliente != null) {
            txtId.setText(String.valueOf(cliente.getId_cliente()));
            txtId.setEditable(false); // Impedir edição do ID ao alterar
            txtNome.setText(cliente.getNome());
            txtNome.setBorder(bordaPadrao);
        }
    }

    /**
     * Atualiza a tabela gráfica com a lista de clientes.
     */
    public void exibirListaClientes(List<Cliente> clientes) {
        tableModel.setRowCount(0);
        if (clientes != null) {
            for (Cliente c : clientes) {
                tableModel.addRow(new Object[]{c.getId_cliente(), c.getNome()});
            }
        }
    }
}
