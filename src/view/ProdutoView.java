package view;

import controller.ProdutoController;
import model.Produto;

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
 * Painel de visão para gerenciamento de Produtos.
 */
public class ProdutoView extends JPanel {

    private final ProdutoController controller;
    private final JTabbedPane parentTabbedPane;
    private final int tabIndex;

    // Componentes de Input
    private JTextField txtCodigo;
    private JTextField txtNome;
    private JTextField txtPreco;
    private JTextField txtEstoque;
    private JTextField txtBusca;

    // Tabelas e Modelos
    private JTable tblProdutos;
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
            new LineBorder(new Color(26, 115, 232), 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
    );
    private final Border bordaErro = BorderFactory.createCompoundBorder(
            new LineBorder(new Color(217, 83, 79), 2),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
    );

    public ProdutoView(ProdutoController controller, JTabbedPane parentTabbedPane, int tabIndex) {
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
                        " Cadastro de Produto ",
                        0, 0,
                        new Font("Segoe UI", Font.BOLD, 14),
                        new Color(50, 50, 50)
                ),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Label Código
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0;
        JLabel lblCodigo = new JLabel("Código:");
        lblCodigo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlForm.add(lblCodigo, gbc);

        // Campo Código
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weightx = 1;
        txtCodigo = new JTextField();
        txtCodigo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtCodigo.setBorder(bordaPadrao);
        pnlForm.add(txtCodigo, gbc);

        // Label Nome
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0;
        JLabel lblNome = new JLabel("Nome Produto *:");
        lblNome.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlForm.add(lblNome, gbc);

        // Campo Nome
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.weightx = 1;
        txtNome = new JTextField();
        txtNome.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtNome.setBorder(bordaErro);
        pnlForm.add(txtNome, gbc);

        // Label Preço
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.weightx = 0;
        JLabel lblPreco = new JLabel("Preço Unitário (R$)*:");
        lblPreco.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlForm.add(lblPreco, gbc);

        // Campo Preço
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.weightx = 1;
        txtPreco = new JTextField();
        txtPreco.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtPreco.setBorder(bordaErro);
        pnlForm.add(txtPreco, gbc);

        // Label Estoque
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.weightx = 0;
        JLabel lblEstoque = new JLabel("Qtd Estoque *:");
        lblEstoque.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlForm.add(lblEstoque, gbc);

        // Campo Estoque
        gbc.gridx = 1; gbc.gridy = 3;
        gbc.weightx = 1;
        txtEstoque = new JTextField();
        txtEstoque.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtEstoque.setBorder(bordaErro);
        pnlForm.add(txtEstoque, gbc);

        // Painel de Botões do Formulário
        JPanel pnlBotoesForm = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        pnlBotoesForm.setBackground(Color.WHITE);

        btnNovo = criarBotaoModerno("Novo", new Color(240, 240, 240), Color.DARK_GRAY);
        btnSalvar = criarBotaoModerno("Salvar", new Color(26, 115, 232), Color.WHITE);
        btnLimpar = criarBotaoModerno("Limpar", new Color(220, 220, 220), Color.DARK_GRAY);

        pnlBotoesForm.add(btnNovo);
        pnlBotoesForm.add(btnLimpar);
        pnlBotoesForm.add(btnSalvar);

        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        pnlForm.add(pnlBotoesForm, gbc);

        // Painel Direito/Central: Listagem e Pesquisa
        JPanel pnlListagem = new JPanel(new BorderLayout(10, 10));
        pnlListagem.setBackground(Color.WHITE);

        // Barra de busca
        JPanel pnlBusca = new JPanel(new BorderLayout(10, 10));
        pnlBusca.setBackground(Color.WHITE);
        pnlBusca.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        JLabel lblBusca = new JLabel("Buscar por Nome/Cód:");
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
        tableModel = new DefaultTableModel(new Object[]{"Código", "Nome Produto", "Preço (R$)", "Qtd Estoque"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblProdutos = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component comp = super.prepareRenderer(renderer, row, column);
                if (!isRowSelected(row)) {
                    comp.setBackground(row % 2 == 0 ? new Color(250, 250, 250) : Color.WHITE);
                } else {
                    comp.setBackground(new Color(225, 238, 254));
                    comp.setForeground(Color.BLACK);
                }
                return comp;
            }
        };

        tblProdutos.setRowHeight(28);
        tblProdutos.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblProdutos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblProdutos.getTableHeader().setBackground(new Color(240, 240, 240));
        tblProdutos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblProdutos.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollTabela = new JScrollPane(tblProdutos);
        scrollTabela.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        pnlListagem.add(scrollTabela, BorderLayout.CENTER);

        // Divisor principal
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pnlForm, pnlListagem);
        splitPane.setDividerLocation(360);
        splitPane.setBorder(null);
        splitPane.setBackground(Color.WHITE);

        add(splitPane, BorderLayout.CENTER);

        // Configurar Ações
        btnNovo.addActionListener(e -> sugerirProximoCodigo());
        btnLimpar.addActionListener(e -> limparFormulario());
        btnSalvar.addActionListener(e -> salvarProduto());
        btnExcluir.addActionListener(e -> excluirProdutoSelecionado());
        btnConsultar.addActionListener(e -> filtrarProdutos());

        txtBusca.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filtrarProdutos(); }
            public void removeUpdate(DocumentEvent e) { filtrarProdutos(); }
            public void changedUpdate(DocumentEvent e) { filtrarProdutos(); }
        });

        tblProdutos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblProdutos.getSelectedRow() != -1) {
                carregarProdutoSelecionado();
            }
        });

        // Adicionar Listeners para Validação após todos os campos serem criados
        adicionarListenersValidacao();
    }

    private void adicionarListenersValidacao() {
        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { validarCampos(); }
            public void removeUpdate(DocumentEvent e) { validarCampos(); }
            public void changedUpdate(DocumentEvent e) { validarCampos(); }
        };

        txtNome.getDocument().addDocumentListener(dl);
        txtPreco.getDocument().addDocumentListener(dl);
        txtEstoque.getDocument().addDocumentListener(dl);

        FocusListener fl = new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                JTextField source = (JTextField) e.getSource();
                source.setBorder(bordaFoco);
            }

            @Override
            public void focusLost(FocusEvent e) {
                validarCampos();
            }
        };

        txtCodigo.addFocusListener(fl);
        txtNome.addFocusListener(fl);
        txtPreco.addFocusListener(fl);
        txtEstoque.addFocusListener(fl);
        txtBusca.addFocusListener(fl);
    }

    private void validarCampos() {
        // Validação Nome
        if (txtNome.getText().trim().isEmpty()) {
            txtNome.setBorder(bordaErro);
        } else {
            txtNome.setBorder(txtNome.isFocusOwner() ? bordaFoco : bordaPadrao);
        }

        // Validação Preço
        try {
            double p = Double.parseDouble(txtPreco.getText().trim());
            if (p < 0) {
                txtPreco.setBorder(bordaErro);
            } else {
                txtPreco.setBorder(txtPreco.isFocusOwner() ? bordaFoco : bordaPadrao);
            }
        } catch (Exception e) {
            txtPreco.setBorder(bordaErro);
        }

        // Validação Estoque
        try {
            int q = Integer.parseInt(txtEstoque.getText().trim());
            if (q < 0) {
                txtEstoque.setBorder(bordaErro);
            } else {
                txtEstoque.setBorder(txtEstoque.isFocusOwner() ? bordaFoco : bordaPadrao);
            }
        } catch (Exception e) {
            txtEstoque.setBorder(bordaErro);
        }
    }

    private void registrarAtalhosTeclado() {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control N"), "atalhoNovo");
        getActionMap().put("atalhoNovo", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { sugerirProximoCodigo(); }
        });

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control S"), "atalhoSalvar");
        getActionMap().put("atalhoSalvar", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { salvarProduto(); }
        });

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control F"), "atalhoFocoBusca");
        getActionMap().put("atalhoFocoBusca", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { txtBusca.requestFocusInWindow(); }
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

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) { btn.setBackground(bg.darker()); }
            public void mouseExited(java.awt.event.MouseEvent evt) { btn.setBackground(bg); }
        });
        return btn;
    }

    // Métodos de ação

    private void carregarTabela() {
        List<Produto> produtos = controller.listarProdutos();
        exibirListaProdutos(produtos);
    }

    private void sugerirProximoCodigo() {
        limparFormulario();
        List<Produto> produtos = controller.listarProdutos();
        int maxCod = 0;
        for (Produto p : produtos) {
            if (p.getCod_produto() > maxCod) {
                maxCod = p.getCod_produto();
            }
        }
        txtCodigo.setText(String.valueOf(maxCod + 1));
        txtCodigo.setEditable(false);
        txtNome.requestFocusInWindow();
    }

    private void limparFormulario() {
        txtCodigo.setText("");
        txtCodigo.setEditable(true);
        txtNome.setText("");
        txtPreco.setText("");
        txtEstoque.setText("");
        txtNome.setBorder(bordaErro);
        txtPreco.setBorder(bordaErro);
        txtEstoque.setBorder(bordaErro);
        tblProdutos.clearSelection();
    }

    private void carregarProdutoSelecionado() {
        int r = tblProdutos.getSelectedRow();
        if (r != -1) {
            int cod = (int) tblProdutos.getValueAt(r, 0);
            Produto p = controller.consultarProduto(cod);
            if (p != null) {
                exibirProduto(p);
            }
        }
    }

    private void salvarProduto() {
        try {
            Produto p = coletarDadosProduto();
            if (p == null) return;

            boolean isInclusao = txtCodigo.isEditable() || (controller.consultarProduto(p.getCod_produto()) == null);

            if (isInclusao) {
                controller.incluirProduto(p);
            } else {
                controller.alterarProduto(p);
            }

            JOptionPane.showMessageDialog(this, "Produto gravado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limparFormulario();
            carregarTabela();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Preço e estoque devem ser numéricos.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirProdutoSelecionado() {
        int r = tblProdutos.getSelectedRow();
        if (r == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int cod = (int) tblProdutos.getValueAt(r, 0);
        String nome = (String) tblProdutos.getValueAt(r, 1);

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Tem certeza que deseja excluir o produto " + nome + "?", 
                "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                controller.excluirProduto(cod);
                JOptionPane.showMessageDialog(this, "Produto excluído com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                limparFormulario();
                carregarTabela();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Erro de Integridade", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void filtrarProdutos() {
        String busca = txtBusca.getText().trim().toLowerCase();
        List<Produto> todos = controller.listarProdutos();
        if (busca.isEmpty()) {
            exibirListaProdutos(todos);
            return;
        }

        tableModel.setRowCount(0);
        for (Produto p : todos) {
            if (String.valueOf(p.getCod_produto()).contains(busca) || p.getNome().toLowerCase().contains(busca)) {
                tableModel.addRow(new Object[]{p.getCod_produto(), p.getNome(), String.format("%.2f", p.getPreco()), p.getQtde_produto()});
            }
        }
    }

    // Métodos Obrigatórios UML

    public void exibirMenu() {
        parentTabbedPane.setSelectedIndex(tabIndex);
    }

    public Produto coletarDadosProduto() {
        String codStr = txtCodigo.getText().trim();
        String nome = txtNome.getText().trim();
        String precoStr = txtPreco.getText().trim();
        String estoqueStr = txtEstoque.getText().trim();

        if (codStr.isEmpty() || nome.isEmpty() || precoStr.isEmpty() || estoqueStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos os campos marcados com * são obrigatórios.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            validarCampos();
            return null;
        }

        int cod = Integer.parseInt(codStr);
        double preco = Double.parseDouble(precoStr);
        int estoque = Integer.parseInt(estoqueStr);

        return new Produto(cod, nome, preco, estoque);
    }

    public void exibirProduto(Produto produto) {
        if (produto != null) {
            txtCodigo.setText(String.valueOf(produto.getCod_produto()));
            txtCodigo.setEditable(false);
            txtNome.setText(produto.getNome());
            txtPreco.setText(String.valueOf(produto.getPreco()));
            txtEstoque.setText(String.valueOf(produto.getQtde_produto()));
            
            txtNome.setBorder(bordaPadrao);
            txtPreco.setBorder(bordaPadrao);
            txtEstoque.setBorder(bordaPadrao);
        }
    }

    public void exibirListaProdutos(List<Produto> produtos) {
        tableModel.setRowCount(0);
        if (produtos != null) {
            for (Produto p : produtos) {
                tableModel.addRow(new Object[]{
                    p.getCod_produto(), 
                    p.getNome(), 
                    String.format("%.2f", p.getPreco()), 
                    p.getQtde_produto()
                });
            }
        }
    }
}
