package view;

import controller.ItemController;
import model.Item;
import model.Pedido;
import model.Produto;
import repository.PedidoRepository;
import repository.ProdutoRepository;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.util.List;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

/**
 * Painel de visão para gerenciamento de Itens de Pedido.
 */
public class ItemView extends JPanel {

    private final ItemController controller;
    private final JTabbedPane parentTabbedPane;
    private final int tabIndex;

    // Componentes de Input
    private JComboBox<Pedido> cbPedido;
    private JTextField txtSeq;
    private JComboBox<Produto> cbProduto;
    private JTextField txtQuantidade;
    private JTextField txtPrecoUnitario;
    private JTextField txtPrecoTotal;

    // Componente Informativo de Estoque Disponível
    private JLabel lblEstoqueInfo;

    // Tabelas e Modelos
    private JTable tblItens;
    private DefaultTableModel tableModel;

    // Botões
    private JButton btnNovo;
    private JButton btnSalvar;
    private JButton btnExcluir;
    private JButton btnLimpar;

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

    public ItemView(ItemController controller, JTabbedPane parentTabbedPane, int tabIndex) {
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

    /**
     * Atualiza as JComboBoxes de Pedidos e Produtos de forma dinâmica.
     */
    public void atualizarDropdowns() {
        // Guardar pedido selecionado atualmente, se houver
        Pedido anterior = (Pedido) cbPedido.getSelectedItem();

        cbPedido.removeAllItems();
        List<Pedido> pedidos = PedidoRepository.getInstance().listar();
        for (Pedido p : pedidos) {
            cbPedido.addItem(p);
        }

        // Tentar restaurar seleção
        if (anterior != null) {
            for (int i = 0; i < cbPedido.getItemCount(); i++) {
                if (cbPedido.getItemAt(i).getCod_pedido() == anterior.getCod_pedido()) {
                    cbPedido.setSelectedIndex(i);
                    break;
                }
            }
        }

        cbProduto.removeAllItems();
        List<Produto> produtos = ProdutoRepository.getInstance().listar();
        for (Produto pr : produtos) {
            cbProduto.addItem(pr);
        }
    }

    /**
     * Permite que outras telas selecionem um pedido diretamente neste painel.
     */
    public void selecionarPedido(int codPedido) {
        atualizarDropdowns();
        for (int i = 0; i < cbPedido.getItemCount(); i++) {
            Pedido p = cbPedido.getItemAt(i);
            if (p.getCod_pedido() == codPedido) {
                cbPedido.setSelectedIndex(i);
                break;
            }
        }
    }

    private void inicializarComponentes() {
        // Painel Esquerdo: Formulário
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(Color.WHITE);
        pnlForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                        " Item de Pedido ",
                        0, 0,
                        new Font("Segoe UI", Font.BOLD, 14),
                        new Color(50, 50, 50)
                ),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Label Seleção de Pedido
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.weightx = 0;
        JLabel lblPedido = new JLabel("Pedido *:");
        lblPedido.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlForm.add(lblPedido, gbc);

        // Dropdown Pedido
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weightx = 1;
        cbPedido = new JComboBox<>();
        cbPedido.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        pnlForm.add(cbPedido, gbc);

        // Label Sequencial Item
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.weightx = 0;
        JLabel lblSeq = new JLabel("Sequencial *:");
        lblSeq.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlForm.add(lblSeq, gbc);

        // Campo Sequencial
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.weightx = 1;
        txtSeq = new JTextField();
        txtSeq.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtSeq.setBorder(bordaPadrao);
        pnlForm.add(txtSeq, gbc);

        // Label Produto
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.weightx = 0;
        JLabel lblProduto = new JLabel("Produto *:");
        lblProduto.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlForm.add(lblProduto, gbc);

        // Dropdown Produto
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.weightx = 1;
        cbProduto = new JComboBox<>();
        cbProduto.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        pnlForm.add(cbProduto, gbc);

        // Label Quantidade
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.weightx = 0;
        JLabel lblQtd = new JLabel("Quantidade *:");
        lblQtd.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlForm.add(lblQtd, gbc);

        // Campo Quantidade
        gbc.gridx = 1; gbc.gridy = 3;
        gbc.weightx = 1;
        txtQuantidade = new JTextField();
        txtQuantidade.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtQuantidade.setBorder(bordaErro);
        pnlForm.add(txtQuantidade, gbc);

        // Label Informativo Estoque
        gbc.gridx = 1; gbc.gridy = 4;
        lblEstoqueInfo = new JLabel("Estoque disponível: -");
        lblEstoqueInfo.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblEstoqueInfo.setForeground(Color.GRAY);
        pnlForm.add(lblEstoqueInfo, gbc);

        // Label Preço Unitário
        gbc.gridx = 0; gbc.gridy = 5;
        gbc.weightx = 0;
        JLabel lblPrecoUni = new JLabel("Preço Unitário (R$):");
        lblPrecoUni.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlForm.add(lblPrecoUni, gbc);

        // Campo Preço Unitário (Somente leitura para novos, mantém da inclusão original para edição)
        gbc.gridx = 1; gbc.gridy = 5;
        gbc.weightx = 1;
        txtPrecoUnitario = new JTextField();
        txtPrecoUnitario.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtPrecoUnitario.setEditable(false);
        txtPrecoUnitario.setBackground(new Color(245, 245, 245));
        txtPrecoUnitario.setBorder(bordaPadrao);
        pnlForm.add(txtPrecoUnitario, gbc);

        // Label Preço Total do Item
        gbc.gridx = 0; gbc.gridy = 6;
        gbc.weightx = 0;
        JLabel lblPrecoTot = new JLabel("Preço Total (R$):");
        lblPrecoTot.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pnlForm.add(lblPrecoTot, gbc);

        // Campo Preço Total do Item (Calculado, não editável)
        gbc.gridx = 1; gbc.gridy = 6;
        gbc.weightx = 1;
        txtPrecoTotal = new JTextField();
        txtPrecoTotal.setFont(new Font("Segoe UI", Font.BOLD, 12));
        txtPrecoTotal.setEditable(false);
        txtPrecoTotal.setBackground(new Color(245, 245, 245));
        txtPrecoTotal.setBorder(bordaPadrao);
        pnlForm.add(txtPrecoTotal, gbc);

        // Adicionar Listeners de foco, cálculo e validações
        adicionarListenersValidacao();

        // Painel de Botões do Formulário
        JPanel pnlBotoesForm = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        pnlBotoesForm.setBackground(Color.WHITE);

        btnNovo = criarBotaoModerno("Novo Item", new Color(240, 240, 240), Color.DARK_GRAY);
        btnSalvar = criarBotaoModerno("Salvar Item", new Color(26, 115, 232), Color.WHITE);
        btnLimpar = criarBotaoModerno("Limpar", new Color(220, 220, 220), Color.DARK_GRAY);

        pnlBotoesForm.add(btnNovo);
        pnlBotoesForm.add(btnLimpar);
        pnlBotoesForm.add(btnSalvar);

        gbc.gridx = 0; gbc.gridy = 7;
        gbc.gridwidth = 2;
        pnlForm.add(pnlBotoesForm, gbc);

        // Painel Direito/Central: Listagem filtrada por pedido
        JPanel pnlListagem = new JPanel(new BorderLayout(10, 10));
        pnlListagem.setBackground(Color.WHITE);

        // Título informativo da listagem
        JPanel pnlTituloListagem = new JPanel(new BorderLayout());
        pnlTituloListagem.setBackground(Color.WHITE);
        pnlTituloListagem.setBorder(BorderFactory.createEmptyBorder(0, 0, 5, 0));

        JLabel lblListaItens = new JLabel("Itens do Pedido Selecionado:");
        lblListaItens.setFont(new Font("Segoe UI", Font.BOLD, 13));
        pnlTituloListagem.add(lblListaItens, BorderLayout.WEST);

        btnExcluir = criarBotaoModerno("Excluir Item", new Color(217, 83, 79), Color.WHITE);
        pnlTituloListagem.add(btnExcluir, BorderLayout.EAST);
        pnlListagem.add(pnlTituloListagem, BorderLayout.NORTH);

        // Tabela Estilizada
        tableModel = new DefaultTableModel(new Object[]{"Seq", "Cód Produto", "Produto", "Quantidade", "Preço Unitário (R$)", "Total (R$)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblItens = new JTable(tableModel) {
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

        tblItens.setRowHeight(28);
        tblItens.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblItens.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblItens.getTableHeader().setBackground(new Color(240, 240, 240));
        tblItens.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblItens.getTableHeader().setReorderingAllowed(false);

        JScrollPane scrollTabela = new JScrollPane(tblItens);
        scrollTabela.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        pnlListagem.add(scrollTabela, BorderLayout.CENTER);

        // Divisor principal
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, pnlForm, pnlListagem);
        splitPane.setDividerLocation(360);
        splitPane.setBorder(null);
        splitPane.setBackground(Color.WHITE);

        add(splitPane, BorderLayout.CENTER);

        // Configurar Ações dos componentes
        btnNovo.addActionListener(e -> sugerirProximoSequencial());
        btnLimpar.addActionListener(e -> limparFormulario());
        btnSalvar.addActionListener(e -> salvarItem());
        btnExcluir.addActionListener(e -> excluirItemSelecionado());

        // Atualizar listagem quando mudar o Pedido selecionado
        cbPedido.addActionListener(e -> carregarTabela());

        // Atualizar preço unitário ao mudar o Produto selecionado
        cbProduto.addActionListener(e -> atualizarPrecoProdutoSelecionado());

        tblItens.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tblItens.getSelectedRow() != -1) {
                carregarItemSelecionado();
            }
        });
    }

    private void adicionarListenersValidacao() {
        // Recalcular preço total em tempo real quando digitar quantidade
        txtQuantidade.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { recalcularPrecoTotal(); validarQuantidade(); }
            public void removeUpdate(DocumentEvent e) { recalcularPrecoTotal(); validarQuantidade(); }
            public void changedUpdate(DocumentEvent e) { recalcularPrecoTotal(); validarQuantidade(); }
        });

        FocusListener fl = new FocusListener() {
            @Override
            public void focusGained(FocusEvent e) {
                JTextField source = (JTextField) e.getSource();
                source.setBorder(bordaFoco);
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (e.getSource() == txtQuantidade) {
                    validarQuantidade();
                } else {
                    ((JTextField) e.getSource()).setBorder(bordaPadrao);
                }
            }
        };

        txtSeq.addFocusListener(fl);
        txtQuantidade.addFocusListener(fl);
    }

    private void atualizarPrecoProdutoSelecionado() {
        Produto p = (Produto) cbProduto.getSelectedItem();
        if (p != null) {
            // Se o campo de sequencial estiver editável, significa que estamos criando um item,
            // então atualizamos o preço unitário dinamicamente com o preço do produto.
            if (txtSeq.isEditable()) {
                txtPrecoUnitario.setText(String.valueOf(p.getPreco()));
            }
            lblEstoqueInfo.setText("Estoque disponível: " + p.getQtde_produto() + " un.");
            recalcularPrecoTotal();
        } else {
            lblEstoqueInfo.setText("Estoque disponível: -");
        }
    }

    private void recalcularPrecoTotal() {
        try {
            double precoUni = Double.parseDouble(txtPrecoUnitario.getText().trim());
            int qtd = Integer.parseInt(txtQuantidade.getText().trim());
            if (qtd > 0) {
                txtPrecoTotal.setText(String.format("%.2f", qtd * precoUni));
            } else {
                txtPrecoTotal.setText("0.00");
            }
        } catch (Exception e) {
            txtPrecoTotal.setText("0.00");
        }
    }

    private void validarQuantidade() {
        try {
            int q = Integer.parseInt(txtQuantidade.getText().trim());
            Produto p = (Produto) cbProduto.getSelectedItem();
            if (q <= 0 || (p != null && q > p.getQtde_produto() && txtSeq.isEditable())) {
                txtQuantidade.setBorder(bordaErro);
            } else {
                txtQuantidade.setBorder(txtQuantidade.isFocusOwner() ? bordaFoco : bordaPadrao);
            }
        } catch (Exception e) {
            txtQuantidade.setBorder(bordaErro);
        }
    }

    private void registrarAtalhosTeclado() {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control N"), "atalhoNovo");
        getActionMap().put("atalhoNovo", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { sugerirProximoSequencial(); }
        });

        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("control S"), "atalhoSalvar");
        getActionMap().put("atalhoSalvar", new AbstractAction() {
            public void actionPerformed(ActionEvent e) { salvarItem(); }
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
        Pedido ped = (Pedido) cbPedido.getSelectedItem();
        if (ped != null) {
            List<Item> itens = controller.listarItensPorPedido(ped.getCod_pedido());
            exibirListaItens(itens);
        } else {
            tableModel.setRowCount(0);
        }
    }

    private void sugerirProximoSequencial() {
        Pedido ped = (Pedido) cbPedido.getSelectedItem();
        if (ped == null) {
            JOptionPane.showMessageDialog(this, "Selecione ou cadastre um pedido primeiro.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        txtSeq.setText("");
        txtSeq.setEditable(true);
        txtQuantidade.setText("");
        txtQuantidade.setBorder(bordaErro);

        List<Item> itens = controller.listarItensPorPedido(ped.getCod_pedido());
        int maxSeq = 0;
        for (Item it : itens) {
            if (it.getSeq_item() > maxSeq) {
                maxSeq = it.getSeq_item();
            }
        }

        txtSeq.setText(String.valueOf(maxSeq + 1));
        cbProduto.requestFocusInWindow();
        atualizarPrecoProdutoSelecionado();
    }

    private void limparFormulario() {
        atualizarDropdowns();
        txtSeq.setText("");
        txtSeq.setEditable(true);
        txtQuantidade.setText("");
        txtPrecoUnitario.setText("0.00");
        txtPrecoTotal.setText("0.00");
        
        txtSeq.setBorder(bordaPadrao);
        txtQuantidade.setBorder(bordaErro);
        tblItens.clearSelection();
        atualizarPrecoProdutoSelecionado();
    }

    private void carregarItemSelecionado() {
        int r = tblItens.getSelectedRow();
        if (r != -1) {
            Pedido ped = (Pedido) cbPedido.getSelectedItem();
            if (ped != null) {
                int seq = (int) tblItens.getValueAt(r, 0);
                Item item = controller.consultarItem(ped.getCod_pedido(), seq);
                if (item != null) {
                    exibirItem(item);
                }
            }
        }
    }

    private void salvarItem() {
        try {
            Item item = coletarDadosItem();
            if (item == null) return;

            // Se o sequencial estava editável, é uma inclusão nova de item de pedido
            boolean isInclusao = txtSeq.isEditable();

            if (isInclusao) {
                controller.incluirItem(item);
            } else {
                controller.alterarItem(item);
            }

            JOptionPane.showMessageDialog(this, "Item de pedido gravado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            
            // Recarregar os cabeçalhos de pedidos (especialmente para atualizar o valor total)
            int selectedPedCod = item.getCod_pedido();
            limparFormulario();
            selecionarPedido(selectedPedCod);
            carregarTabela();
            
            // Sincronizar painel de Pedidos
            for (int i = 0; i < parentTabbedPane.getTabCount(); i++) {
                Component c = parentTabbedPane.getComponentAt(i);
                if (c instanceof PedidoView) {
                    ((PedidoView) c).carregarTabela();
                    break;
                }
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Sequencial e quantidade devem ser numéricos.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Erro de Estoque / Validação", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void excluirItemSelecionado() {
        int r = tblItens.getSelectedRow();
        if (r == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um item na tabela para excluir.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Pedido ped = (Pedido) cbPedido.getSelectedItem();
        if (ped == null) return;

        int seq = (int) tblItens.getValueAt(r, 0);

        int confirm = JOptionPane.showConfirmDialog(this, 
                "Tem certeza que deseja excluir o item sequencial " + seq + "?\n(Isso restaurará a quantidade ao estoque do produto!)", 
                "Confirmar Exclusão de Item", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                controller.excluirItem(ped.getCod_pedido(), seq);
                JOptionPane.showMessageDialog(this, "Item excluído e estoque restaurado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                
                int selectedPedCod = ped.getCod_pedido();
                limparFormulario();
                selecionarPedido(selectedPedCod);
                carregarTabela();

                // Sincronizar painel de Pedidos
                for (int i = 0; i < parentTabbedPane.getTabCount(); i++) {
                    Component c = parentTabbedPane.getComponentAt(i);
                    if (c instanceof PedidoView) {
                        ((PedidoView) c).carregarTabela();
                        break;
                    }
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Métodos Obrigatórios UML

    public void exibirMenu() {
        parentTabbedPane.setSelectedIndex(tabIndex);
    }

    public Item coletarDadosItem() {
        Pedido ped = (Pedido) cbPedido.getSelectedItem();
        String seqStr = txtSeq.getText().trim();
        Produto prod = (Produto) cbProduto.getSelectedItem();
        String qtdStr = txtQuantidade.getText().trim();

        if (ped == null || seqStr.isEmpty() || prod == null || qtdStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Todos os campos marcados com * são obrigatórios.", "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            return null;
        }

        int codPedido = ped.getCod_pedido();
        int seq = Integer.parseInt(seqStr);
        int codProduto = prod.getCod_produto();
        int qtd = Integer.parseInt(qtdStr);
        double precoUni = Double.parseDouble(txtPrecoUnitario.getText().trim());
        double precoTotal = precoUni * qtd;

        return new Item(codPedido, seq, codProduto, qtd, precoUni, precoTotal);
    }

    public void exibirItem(Item item) {
        if (item != null) {
            txtSeq.setText(String.valueOf(item.getSeq_item()));
            txtSeq.setEditable(false); // Impedir edição da chave primária composta
            
            // Selecionar o produto na JComboBox correspondente
            for (int i = 0; i < cbProduto.getItemCount(); i++) {
                Produto pr = cbProduto.getItemAt(i);
                if (pr.getCod_produto() == item.getCod_produto()) {
                    cbProduto.setSelectedIndex(i);
                    break;
                }
            }

            txtQuantidade.setText(String.valueOf(item.getQtde_itens()));
            txtPrecoUnitario.setText(String.valueOf(item.getPreco_uni_item()));
            txtPrecoTotal.setText(String.format("%.2f", item.getPreco_total()));

            txtSeq.setBorder(bordaPadrao);
            txtQuantidade.setBorder(bordaPadrao);
            
            Produto prod = ProdutoRepository.getInstance().consultar(item.getCod_produto());
            if (prod != null) {
                lblEstoqueInfo.setText("Estoque disponível: " + prod.getQtde_produto() + " un. (+ " + item.getQtde_itens() + " un. deste item)");
            }
        }
    }

    public void exibirListaItens(List<Item> itens) {
        tableModel.setRowCount(0);
        if (itens != null) {
            for (Item it : itens) {
                Produto prod = ProdutoRepository.getInstance().consultar(it.getCod_produto());
                String nomeProd = (prod == null) ? "Desconhecido" : prod.getNome();

                tableModel.addRow(new Object[]{
                    it.getSeq_item(),
                    it.getCod_produto(),
                    nomeProd,
                    it.getQtde_itens(),
                    String.format("%.2f", it.getPreco_uni_item()),
                    String.format("%.2f", it.getPreco_total())
                });
            }
        }
    }
}
