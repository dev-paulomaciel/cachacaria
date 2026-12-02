package cachacaria.view;

import cachacaria.Sistema;
import cachacaria.model.Compra;
import cachacaria.model.Fornecedor;
import cachacaria.model.Item;
import cachacaria.model.Produto;
import cachacaria.service.RegraNegocioException;
import cachacaria.util.Formato;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;

public class CompraPanel extends JPanel implements Atualizavel {
    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final JComboBox<Fornecedor> comboFornecedor = new JComboBox<>();
    private final JComboBox<Produto> comboProduto = new JComboBox<>();
    private final JSpinner quantidade = new JSpinner(new SpinnerNumberModel(1, 1, 99999, 1));
    private final JTextField custo = new JTextField(8);
    private final DefaultTableModel modeloCarrinho = Tabelas.modelo("Produto", "Qtd", "Custo unit.", "Subtotal");
    private final JTable tabelaCarrinho = Tabelas.tabela(modeloCarrinho, null);
    private final JLabel lblTotal = new JLabel("Total: " + Formato.moeda(0));
    private final transient List<Item> carrinho = new ArrayList<>();
    private final DefaultTableModel modeloHistorico = Tabelas.modelo("Nº", "Data", "Fornecedor", "Itens", "Total");
    private final JTable tabelaHistorico = Tabelas.tabela(modeloHistorico, null);
    private transient List<Compra> comprasExibidas = new ArrayList<>();

    public CompraPanel(Sistema sistema) {
        super(new BorderLayout(8, 8));
        this.sistema = sistema;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        comboFornecedor.setPreferredSize(new Dimension(300, 26));
        comboProduto.setPreferredSize(new Dimension(340, 26));
        comboProduto.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                          boolean selecionado, boolean foco) {
                if (valor instanceof Produto) {
                    Produto p = (Produto) valor;
                    valor = p.getNome() + "   |   estoque: " + p.getEstoque() + " (mín. " + p.getEstoqueMinimo() + ")";
                }
                return super.getListCellRendererComponent(lista, valor, indice, selecionado, foco);
            }
        });
        comboProduto.addActionListener(e -> {
            Produto p = (Produto) comboProduto.getSelectedItem();
            if (p != null) custo.setText(Formato.numero(p.getPrecoCusto()));
        });

        JButton adicionar = new JButton("Adicionar item");
        JButton remover = new JButton("Remover item");
        JButton finalizar = new JButton("Registrar compra");
        JButton limpar = new JButton("Limpar");
        adicionar.addActionListener(e -> adicionarItem());
        remover.addActionListener(e -> removerItem());
        finalizar.addActionListener(e -> registrar());
        limpar.addActionListener(e -> { carrinho.clear(); atualizarCarrinho(); });
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 16f));

        JPanel linha1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linha1.add(new JLabel("Fornecedor:"));
        linha1.add(comboFornecedor);
        JPanel linha2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linha2.add(new JLabel("Produto:"));
        linha2.add(comboProduto);
        linha2.add(new JLabel("Qtd:"));
        linha2.add(quantidade);
        linha2.add(new JLabel("Custo unit. (R$):"));
        linha2.add(custo);
        linha2.add(adicionar);
        linha2.add(remover);
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.add(linha1, BorderLayout.NORTH);
        cabecalho.add(linha2, BorderLayout.SOUTH);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodape.add(lblTotal);
        rodape.add(limpar);
        rodape.add(finalizar);

        JPanel nova = new JPanel(new BorderLayout(6, 6));
        nova.setBorder(BorderFactory.createTitledBorder("Nova compra"));
        nova.add(cabecalho, BorderLayout.NORTH);
        nova.add(new JScrollPane(tabelaCarrinho), BorderLayout.CENTER);
        nova.add(rodape, BorderLayout.SOUTH);

        JButton detalhes = new JButton("Ver itens");
        JButton alterar = new JButton("Alterar fornecedor");
        JButton cancelar = new JButton("Cancelar compra");
        detalhes.addActionListener(e -> verItens());
        alterar.addActionListener(e -> alterarFornecedor());
        cancelar.addActionListener(e -> cancelarCompra());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(detalhes);
        botoes.add(alterar);
        botoes.add(cancelar);
        JPanel historico = new JPanel(new BorderLayout(6, 6));
        historico.setBorder(BorderFactory.createTitledBorder("Histórico de compras"));
        historico.add(new JScrollPane(tabelaHistorico), BorderLayout.CENTER);
        historico.add(botoes, BorderLayout.SOUTH);

        JSplitPane divisor = new JSplitPane(JSplitPane.VERTICAL_SPLIT, nova, historico);
        divisor.setResizeWeight(0.55);
        add(divisor, BorderLayout.CENTER);

        recarregar();
    }

    @Override
    public void recarregar() {
        Fornecedor f = (Fornecedor) comboFornecedor.getSelectedItem();
        Produto p = (Produto) comboProduto.getSelectedItem();
        comboFornecedor.removeAllItems();
        for (Fornecedor x : sistema.fornecedores().listar()) {
            comboFornecedor.addItem(x);
            if (f != null && x.getId() == f.getId()) comboFornecedor.setSelectedItem(x);
        }
        comboProduto.removeAllItems();
        for (Produto x : sistema.produtos().listar()) {
            comboProduto.addItem(x);
            if (p != null && x.getId() == p.getId()) comboProduto.setSelectedItem(x);
        }
        comprasExibidas = sistema.compras().listar();
        modeloHistorico.setRowCount(0);
        for (Compra c : comprasExibidas) {
            modeloHistorico.addRow(new Object[]{c.getId(), Formato.dataHora(c.getData()), c.getFornecedorNome(),
                    c.getQuantidadeItens(), c.getTotal()});
        }
        Tabelas.ajustarColunas(tabelaHistorico);
    }

    private void adicionarItem() {
        Produto p = (Produto) comboProduto.getSelectedItem();
        if (p == null) {
            Dialogos.aviso(this, "Cadastre um produto antes de comprar.");
            return;
        }
        double valor;
        try {
            valor = Formato.parseNumero(custo.getText());
        } catch (NumberFormatException e) {
            Dialogos.aviso(this, "Informe um custo unitário válido.");
            return;
        }
        if (valor < 0) {
            Dialogos.aviso(this, "O custo não pode ser negativo.");
            return;
        }
        carrinho.add(Item.deCompra(p, (Integer) quantidade.getValue(), valor));
        atualizarCarrinho();
    }

    private void removerItem() {
        int visivel = tabelaCarrinho.getSelectedRow();
        if (visivel < 0) {
            Dialogos.aviso(this, "Selecione um item da lista.");
            return;
        }
        carrinho.remove(tabelaCarrinho.convertRowIndexToModel(visivel));
        atualizarCarrinho();
    }

    private void atualizarCarrinho() {
        modeloCarrinho.setRowCount(0);
        double total = 0;
        for (Item i : carrinho) {
            modeloCarrinho.addRow(new Object[]{i.getProdutoNome(), i.getQuantidade(), i.getPrecoUnitario(), i.getSubtotal()});
            total += i.getSubtotal();
        }
        lblTotal.setText("Total: " + Formato.moeda(total));
        Tabelas.ajustarColunas(tabelaCarrinho);
    }

    private void registrar() {
        try {
            Compra c = sistema.compras().registrar((Fornecedor) comboFornecedor.getSelectedItem(), new ArrayList<>(carrinho));
            carrinho.clear();
            atualizarCarrinho();
            recarregar();
            Dialogos.info(this, "Compra registrada", "Compra nº " + c.getId() + " registrada: "
                    + Formato.moeda(c.getTotal()) + ".\nO estoque foi atualizado.");
        } catch (RegraNegocioException e) {
            Dialogos.aviso(this, e.getMessage());
        }
    }

    private Compra compraSelecionada() {
        int visivel = tabelaHistorico.getSelectedRow();
        if (visivel < 0) {
            Dialogos.aviso(this, "Selecione uma compra no histórico.");
            return null;
        }
        return comprasExibidas.get(tabelaHistorico.convertRowIndexToModel(visivel));
    }

    private void verItens() {
        Compra c = compraSelecionada();
        if (c == null) return;
        StringBuilder sb = new StringBuilder();
        sb.append("Compra nº ").append(c.getId()).append(" - ").append(Formato.dataHora(c.getData())).append('\n');
        sb.append("Fornecedor: ").append(c.getFornecedorNome()).append("\n\n");
        for (Item i : c.getItens()) {
            sb.append(String.format("%-30.30s %4d x %12s = %12s%n", i.getProdutoNome(), i.getQuantidade(),
                    Formato.moeda(i.getPrecoUnitario()), Formato.moeda(i.getSubtotal())));
        }
        sb.append("\nTOTAL: ").append(Formato.moeda(c.getTotal()));
        Dialogos.mostrarTexto(this, "Itens da compra", sb.toString());
    }

    private void alterarFornecedor() {
        Compra c = compraSelecionada();
        if (c == null) return;
        List<Fornecedor> fornecedores = sistema.fornecedores().listar();
        if (fornecedores.isEmpty()) {
            Dialogos.aviso(this, "Não há fornecedores cadastrados.");
            return;
        }
        Object novo = JOptionPane.showInputDialog(this, "Novo fornecedor da compra nº " + c.getId() + ":",
                "Alterar fornecedor", JOptionPane.QUESTION_MESSAGE, null, fornecedores.toArray(), fornecedores.get(0));
        if (novo == null) return;
        try {
            sistema.compras().alterarFornecedor(c.getId(), (Fornecedor) novo);
            recarregar();
        } catch (RegraNegocioException e) {
            Dialogos.erro(this, e.getMessage());
        }
    }

    private void cancelarCompra() {
        Compra c = compraSelecionada();
        if (c == null) return;
        if (!Dialogos.confirmar(this, "Cancelar a compra nº " + c.getId() + "?\nAs unidades serão retiradas do estoque.")) return;
        try {
            sistema.compras().cancelar(c.getId());
            recarregar();
        } catch (RegraNegocioException e) {
            Dialogos.erro(this, e.getMessage());
        }
    }
}
