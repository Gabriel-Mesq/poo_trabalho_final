package view;

import controller.PedidoController;
import model.Pedido;
import model.Cliente;
import repository.ClienteRepository;
import util.Validador;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

/**
 * Painel de visão para gerenciamento de Pedidos.
 */
public class PedidoView extends JPanel {

    private final PedidoController controller;
    private final JTabbedPane parentTabbedPane;
    private final int tabIndex;
    private final int itemTabIndex;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // Componentes de Input
    private JTextField txtCodigo;
    private JComboBox<Cliente> cbCliente;
    private JTextField txtDataPedido;
    private JTextField txtDataEntrega;
    private JTextField txtValorTotal;
    private JTextField txtBusca;

    // Tabelas e Modelos
    private JTable tblPedidos;
    private DefaultTableModel tableModel;

    // Botões
    private JButton btnNovo;
    private JButton btnSalvar;
    private JButton btnExcluir;
    private JButton btnLimpar;
    private JButton btnConsultar;
    private JButton btnGerenciarItens;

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

    public PedidoView(PedidoController controller, JTabbedPane parentTabbedPane, int tabIndex, int itemTabIndex) {
        this.controller = controller;
        this.parentTabbedPane = parentTabbedPane;
        this.tabIndex = tabIndex;
        this.itemTabIndex = itemTabIndex;

        setLayout(new BorderLayout(15, 15));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(Color.WHITE);

        inicializarComponentes();
        registrarAtalhosTeclado();
        limparFormulario();
        carregarTabela();
    }

    /**
     * Atualiza os clientes disponíveis na JComboBox de forma dinâmica.
     */
    public void atualizarClientes() {
        cbCliente.removeAllItems();
        List<Cliente> clientes = ClienteRepository.getInstance().listar();
        for (Cliente c : clientes) {
            cbCliente.addItem(c);
        }
    }

    private void inicializarComponentes() {
        // Painel Esquerdo: Formulário
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(Color.WHITE);
        pnlForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                        " Detalhes do Pedido ",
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
        JLabel lblCodigo = new JLabel("Cód Pedido:");
        lblCodigo.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlForm.add(lblCodigo, gbc);

        // Campo Código
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weightx = 1;
        txtCodigo = new JTextField();
        txtCodigo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtCodigo.setBorder(bordaPadrao);
        pnlForm.add(txtCodigo, gbc);

        // Label Cliente
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0;
        JLabel lblCliente = new JLabel("Cliente *:");
        lblCliente.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlForm.add(lblCliente, gbc);

        // Dropdown Cliente
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.weightx = 1;
        cbCliente = new JComboBox<>();
        cbCliente.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        pnlForm.add(cbCliente, gbc);

        // Label Data Pedido
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.weightx = 0;
        JLabel lblDataPed = new JLabel("Data Pedido *:");
        lblDataPed.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlForm.add(lblDataPed, gbc);

        // Campo Data Pedido
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.weightx = 1;
        txtDataPedido = new JTextField();
        txtDataPedido.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtDataPedido.setBorder(bordaPadrao);
        pnlForm.add(txtDataPedido, gbc);

        // Label Data Entrega
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.weightx = 0;
        JLabel lblDataEnt = new JLabel("Data Entrega:");
        lblDataEnt.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlForm.add(lblDataEnt, gbc);

        // Campo Data Entrega
        gbc.gridx = 1; gbc.gridy = 3;
        gbc.weightx = 1;
        txtDataEntrega = new JTextField();
        txtDataEntrega.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtDataEntrega.setBorder(bordaPadrao);
        pnlForm.add(txtDataEntrega, gbc);

        // Label Valor Total
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.weightx = 0;
        JLabel lblTotal = new JLabel("Total (R$):");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlForm.add(lblTotal, gbc);

        // Campo Valor Total (Não Editável)
        gbc.gridx = 1; gbc.gridy = 4;
        gbc.weightx = 1;
        txtValorTotal = new JTextField();
        txtValorTotal.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtValorTotal.setEditable(false);
        txtValorTotal.setBackground(new Color(245, 245, 245));
        txtValorTotal.setBorder(bordaPadrao);
        pnlForm.add(txtValorTotal, gbc);

        // Painel de Botões do Formulário
        JPanel pnlBotoesForm = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        pnlBotoesForm.setBackground(Color.WHITE);

        btnNovo = criarBotaoModerno("Novo", new Color(240, 240, 240), Color.DARK_GRAY);
        btnSalvar = criarBotaoModerno("Salvar", new Color(26, 115, 232), Color.WHITE);
        btnLimpar = criarBotaoModerno("Limpar", new Color(220, 220, 220), Color.DARK_GRAY);

        pnlBotoesForm.add(btnNovo);
        pnlBotoesForm.add(btnLimpar);
        pnlBotoesForm.add(btnSalvar);

        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        pnlForm.add(pnlBotoesForm, gbc);

        // Painel Direito/Central: Listagem e Pesquisa
        JPanel pnlListagem = new JPanel(new BorderLayout(10, 10));
        pnlListagem.setBackground(Color.WHITE);

        // Barra de busca
        JPanel pnlBusca = new JPanel(new BorderLayout(10, 10));
        pnlBusca.setBackground(Color.WHITE);
        pnlBusca.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        JLabel lblBusca = new JLabel("Filtro por ID/Cliente:");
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
        btnGerenciarItens = criarBotaoModerno("Gerenciar Itens ➔", new Color(40, 167, 69), Color.WHITE); // Verde Sucesso
        pnlBotoesBusca.add(btnConsultar);
        pnlBotoesBusca.add(btnExcluir);
        pnlBotoesBusca.add(btnGerenciarItens);

        pnlBusca.add(pnlBotoesBusca, BorderLayout.EAST);
        pnlListagem.add(pnlBusca, BorderLayout.NORTH);

        // Tabela Estilizada
        tableModel = new DefaultTableModel(new Object[]{"Cód Pedido", "ID Cliente", "Cliente", "Data Pedido", "Data Entrega", "Total (R$)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblPedidos = new JTable(tableModel) {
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

        tblPedidos.setRowHeight(28);
        tblPedidos.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblPedidos.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblPedidos.getTableHeader().setBackground(new Color(240, 240, 240));
        tblPedidos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPedidos.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollTabela = new JScrollPane(tblPedidos);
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
        btnSalvar.addActionListener(e -> salvarPedido());
        btnExcluir.addActionListener(e -> excluirPedidoSelecionado());
        btnConsultar.addActionListener(e -> filtrarPedidos());
        btnGerenciarItens.addActionListener(e -> gerenciarItens());

        txtBusca.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filtrarPedidos(); }
            public void removeUpdate(DocumentEvent e) { filtrarPedidos(); }
            public void changedUpdate(DocumentEvent e) { filtrarPedidos(); }
        });

        tblPedidos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblPedidos.getSelectedRow() != -1) {
                carregarPedidoSelecionado();
            }
        });

        // Adicionar Listeners de foco e validações em tempo real após todos os campos serem criados
        adicionarListenersValidacao();
    }

    private void adicionarListenersValidacao() {
        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { validarCampos(); }
            public void removeUpdate(DocumentEvent e) { validarCampos(); }
            public void changedUpdate(DocumentEvent e) { validarCampos(); }
        };

        txtDataPedido.getDocument().addDocumentListener(dl);
        txtDataEntrega.getDocument().addDocumentListener(dl);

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
        txtDataPedido.addFocusListener(fl);
        txtDataEntrega.addFocusListener(fl);
        txtBusca.addFocusListener(fl);
    }

    private void validarCampos() {
        // Validação Data Pedido
        try {
            LocalDate.parse(txtDataPedido.getText().trim(), DATE_FORMATTER);
            txtDataPedido.setBorder(txtDataPedido.isFocusOwner() ? bordaFoco : bordaPadrao);
        } catch (Exception e) {
            txtDataPedido.setBorder(bordaErro);
        }

        // Validação Data Entrega (Opcional, mas se preenchida deve ser válida e >= data pedido)
        String entregaStr = txtDataEntrega.getText().trim();
        if (!entregaStr.isEmpty()) {
            try {
                LocalDate ped = LocalDate.parse(txtDataPedido.getText().trim(), DATE_FORMATTER);
                LocalDate ent = LocalDate.parse(entregaStr, DATE_FORMATTER);
                if (ent.isBefore(ped)) {
                    txtDataEntrega.setBorder(bordaErro);
                } else {
                    txtDataEntrega.setBorder(txtDataEntrega.isFocusOwner() ? bordaFoco : bordaPadrao);
                }
            } catch (Exception e) {
                txtDataEntrega.setBorder(bordaErro);
            }
        } else {
            txtDataEntrega.setBorder(txtDataEntrega.isFocusOwner() ? bordaFoco : bordaPadrao);
        }
    }

    private void registrarAtalhosTeclado() {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control N"), "atalhoNovo");
        getActionMap().put("atalhoNovo", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { sugerirProximoCodigo(); }
        });

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control S"), "atalhoSalvar");
        getActionMap().put("atalhoSalvar", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { salvarPedido(); }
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

    public void carregarTabela() {
        List<Pedido> pedidos = controller.listarPedidos();
        exibirListaPedidos(pedidos);
    }

    private void sugerirProximoCodigo() {
        limparFormulario();
        List<Pedido> pedidos = controller.listarPedidos();
        int maxCod = 0;
        for (Pedido p : pedidos) {
            if (p.getCod_pedido() > maxCod) {
                maxCod = p.getCod_pedido();
            }
        }
        txtCodigo.setText(String.valueOf(maxCod + 1));
        txtCodigo.setEditable(false);
        cbCliente.requestFocusInWindow();
    }

    private void limparFormulario() {
        atualizarClientes();
        txtCodigo.setText("");
        txtCodigo.setEditable(true);
        txtDataPedido.setText(LocalDate.now().format(DATE_FORMATTER)); // Sugere data atual
        txtDataEntrega.setText("");
        txtValorTotal.setText("0.00");
        
        txtDataPedido.setBorder(bordaPadrao);
        txtDataEntrega.setBorder(bordaPadrao);
        tblPedidos.clearSelection();
    }

    private void carregarPedidoSelecionado() {
        int r = tblPedidos.getSelectedRow();
        if (r != -1) {
            int cod = (int) tblPedidos.getValueAt(r, 0);
            Pedido p = controller.consultarPedido(cod);
            if (p != null) {
                exibirPedido(p);
            }
        }
    }

    private void salvarPedido() {
        try {
            Pedido p = coletarDadosPedido();
            if (p == null) return;

            boolean isInclusao = txtCodigo.isEditable() || (controller.consultarPedido(p.getCod_pedido()) == null);

            if (isInclusao) {
                controller.incluirPedido(p);
            } else {
                controller.alterarPedido(p);
            }

            JOptionPane.showMessageDialog(this, "Pedido gravado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            limparFormulario();
            carregarTabela();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirPedidoSelecionado() {
        int r = tblPedidos.getSelectedRow();
        if (r == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um pedido na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int cod = (int) tblPedidos.getValueAt(r, 0);

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Tem certeza que deseja excluir o pedido " + cod + "?\n(Isso removerá em cascata todos os itens e devolverá as quantidades ao estoque!)", 
                "Confirmar Exclusão em Cascata", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                controller.excluirPedido(cod);
                JOptionPane.showMessageDialog(this, "Pedido excluído e estoques restaurados com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                limparFormulario();
                carregarTabela();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void filtrarPedidos() {
        String busca = txtBusca.getText().trim().toLowerCase();
        List<Pedido> todos = controller.listarPedidos();
        if (busca.isEmpty()) {
            exibirListaPedidos(todos);
            return;
        }

        tableModel.setRowCount(0);
        for (Pedido p : todos) {
            Cliente cliente = ClienteRepository.getInstance().consultar(p.getId_cliente());
            String nomeCliente = (cliente == null) ? "Desconhecido" : cliente.getNome();

            if (String.valueOf(p.getCod_pedido()).contains(busca) || 
                String.valueOf(p.getId_cliente()).contains(busca) || 
                nomeCliente.toLowerCase().contains(busca)) {
                
                String entregaStr = (p.getDt_entrega() == null) ? "-" : p.getDt_entrega().format(DATE_FORMATTER);
                tableModel.addRow(new Object[]{
                    p.getCod_pedido(),
                    p.getId_cliente(),
                    nomeCliente,
                    p.getDt_pedido().format(DATE_FORMATTER),
                    entregaStr,
                    String.format("%.2f", p.getVlr_total())
                });
            }
        }
    }

    /**
     * Lógica de transição para gerenciar os itens do pedido selecionado
     */
    private void gerenciarItens() {
        int r = tblPedidos.getSelectedRow();
        if (r == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um pedido na tabela para gerenciar seus itens.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int codPedido = (int) tblPedidos.getValueAt(r, 0);
        
        // 1. Alterna para a aba de itens
        parentTabbedPane.setSelectedIndex(itemTabIndex);
        
        // 2. Obtém a ItemView e seleciona o pedido correspondente
        ItemView itemView = (ItemView) parentTabbedPane.getComponentAt(itemTabIndex);
        itemView.selecionarPedido(codPedido);
    }

    // Métodos Obrigatórios UML

    public void exibirMenu() {
        parentTabbedPane.setSelectedIndex(tabIndex);
    }

    public Pedido coletarDadosPedido() {
        String codStr = txtCodigo.getText().trim();
        Cliente cliente = (Cliente) cbCliente.getSelectedItem();
        String dataPedStr = txtDataPedido.getText().trim();
        String dataEntStr = txtDataEntrega.getText().trim();

        if (codStr.isEmpty() || cliente == null || dataPedStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Campos Código, Cliente e Data do Pedido são obrigatórios.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        int cod = Integer.parseInt(codStr);
        LocalDate dtPedido = LocalDate.parse(dataPedStr, DATE_FORMATTER);
        LocalDate dtEntrega = dataEntStr.isEmpty() ? null : LocalDate.parse(dataEntStr, DATE_FORMATTER);
        double vlrTotal = Double.parseDouble(txtValorTotal.getText().trim());

        return new Pedido(cod, cliente.getId_cliente(), dtPedido, dtEntrega, vlrTotal);
    }

    public void exibirPedido(Pedido pedido) {
        if (pedido != null) {
            txtCodigo.setText(String.valueOf(pedido.getCod_pedido()));
            txtCodigo.setEditable(false);

            // Selecionar o cliente na JComboBox
            for (int i = 0; i < cbCliente.getItemCount(); i++) {
                Cliente c = cbCliente.getItemAt(i);
                if (c.getId_cliente() == pedido.getId_cliente()) {
                    cbCliente.setSelectedIndex(i);
                    break;
                }
            }

            txtDataPedido.setText(pedido.getDt_pedido().format(DATE_FORMATTER));
            txtDataEntrega.setText(pedido.getDt_entrega() == null ? "" : pedido.getDt_entrega().format(DATE_FORMATTER));
            txtValorTotal.setText(String.format("%.2f", pedido.getVlr_total()));

            txtDataPedido.setBorder(bordaPadrao);
            txtDataEntrega.setBorder(bordaPadrao);
        }
    }

    public void exibirListaPedidos(List<Pedido> pedidos) {
        tableModel.setRowCount(0);
        if (pedidos != null) {
            for (Pedido p : pedidos) {
                Cliente cliente = ClienteRepository.getInstance().consultar(p.getId_cliente());
                String nomeCliente = (cliente == null) ? "Desconhecido" : cliente.getNome();
                String entregaStr = (p.getDt_entrega() == null) ? "-" : p.getDt_entrega().format(DATE_FORMATTER);

                tableModel.addRow(new Object[]{
                    p.getCod_pedido(),
                    p.getId_cliente(),
                    nomeCliente,
                    p.getDt_pedido().format(DATE_FORMATTER),
                    entregaStr,
                    String.format("%.2f", p.getVlr_total())
                });
            }
        }
    }
}
