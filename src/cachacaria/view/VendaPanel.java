package cachacaria.view;

import cachacaria.Sistema;
import cachacaria.model.Cliente;
import cachacaria.model.FormaPagamento;
import cachacaria.model.Item;
import cachacaria.model.Produto;
import cachacaria.model.Venda;
import cachacaria.service.RegraNegocioException;
import cachacaria.service.ResultadoVenda;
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
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class VendaPanel extends JPanel implements Atualizavel {
    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final JComboBox<Cliente> comboCliente = new JComboBox<>();
    private final JComboBox<Produto> comboProduto = new JComboBox<>();
    private final JSpinner quantidade = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
    private final JComboBox<FormaPagamento> comboPagamento = new JComboBox<>(FormaPagamento.values());
    private final DefaultTableModel modeloCarrinho = Tabelas.modelo("Produto", "Qtd", "Preço unit.", "Subtotal");
    private final JTable tabelaCarrinho = Tabelas.tabela(modeloCarrinho, null);
    private final JLabel lblTotal = new JLabel("Total: " + Formato.moeda(0));
    private final transient List<Item> carrinho = new ArrayList<>();
    private final DefaultTableModel modeloHistorico =
            Tabelas.modelo("Nº", "Data", "Cliente", "Itens", "Total", "Pagamento");
    private final JTable tabelaHistorico = Tabelas.tabela(modeloHistorico, null);
    private transient List<Venda> vendasExibidas = new ArrayList<>();

    public VendaPanel(Sistema sistema) {
        super(new BorderLayout(8, 8));
        this.sistema = sistema;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        comboCliente.setPreferredSize(new Dimension(260, 26));
        comboProduto.setPreferredSize(new Dimension(380, 26));
        comboProduto.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                                                          boolean selecionado, boolean foco) {
                if (valor instanceof Produto) {
                    Produto p = (Produto) valor;
                    valor = p.getNome() + "   |   estoque: " + p.getEstoque() + "   |   " + Formato.moeda(p.getPrecoVenda());
                }
                return super.getListCellRendererComponent(lista, valor, indice, selecionado, foco);
            }
        });

        JButton adicionar = new JButton("Adicionar item");
        JButton remover = new JButton("Remover item");
        JButton finalizar = new JButton("Finalizar venda e emitir fatura");
        JButton limpar = new JButton("Limpar");
        adicionar.addActionListener(e -> adicionarItem());
        remover.addActionListener(e -> removerItem());
        finalizar.addActionListener(e -> finalizarVenda());
        limpar.addActionListener(e -> { carrinho.clear(); atualizarCarrinho(); });
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 16f));

        JPanel linha1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linha1.add(new JLabel("Cliente:"));
        linha1.add(comboCliente);
        JPanel linha2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        linha2.add(new JLabel("Produto:"));
        linha2.add(comboProduto);
        linha2.add(new JLabel("Qtd:"));
        linha2.add(quantidade);
        linha2.add(adicionar);
        linha2.add(remover);
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.add(linha1, BorderLayout.NORTH);
        cabecalho.add(linha2, BorderLayout.SOUTH);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rodape.add(new JLabel("Pagamento:"));
        rodape.add(comboPagamento);
        rodape.add(lblTotal);
        rodape.add(limpar);
        rodape.add(finalizar);

        JPanel nova = new JPanel(new BorderLayout(6, 6));
        nova.setBorder(BorderFactory.createTitledBorder("Nova venda"));
        nova.add(cabecalho, BorderLayout.NORTH);
        nova.add(new JScrollPane(tabelaCarrinho), BorderLayout.CENTER);
        nova.add(rodape, BorderLayout.SOUTH);

        JButton verFatura = new JButton("Ver fatura");
        JButton alterar = new JButton("Alterar pagamento");
        JButton cancelar = new JButton("Cancelar venda");
        verFatura.addActionListener(e -> verFatura());
        alterar.addActionListener(e -> alterarPagamento());
        cancelar.addActionListener(e -> cancelarVenda());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(verFatura);
        botoes.add(alterar);
        botoes.add(cancelar);
        JPanel historico = new JPanel(new BorderLayout(6, 6));
        historico.setBorder(BorderFactory.createTitledBorder("Histórico de vendas"));
        historico.add(new JScrollPane(tabelaHistorico), BorderLayout.CENTER);
        historico.add(botoes, BorderLayout.SOUTH);

        JSplitPane divisor = new JSplitPane(JSplitPane.VERTICAL_SPLIT, nova, historico);
        divisor.setResizeWeight(0.55);
        add(divisor, BorderLayout.CENTER);

        recarregar();
    }

    @Override
    public void recarregar() {
        Cliente c = (Cliente) comboCliente.getSelectedItem();
        Produto p = (Produto) comboProduto.getSelectedItem();
        comboCliente.removeAllItems();
        for (Cliente x : sistema.clientes().listar()) {
            comboCliente.addItem(x);
            if (c != null && x.getId() == c.getId()) comboCliente.setSelectedItem(x);
        }
        comboProduto.removeAllItems();
        for (Produto x : sistema.produtos().listar()) {
            comboProduto.addItem(x);
            if (p != null && x.getId() == p.getId()) comboProduto.setSelectedItem(x);
        }
        vendasExibidas = sistema.vendas().listar();
        modeloHistorico.setRowCount(0);
        for (Venda v : vendasExibidas) {
            modeloHistorico.addRow(new Object[]{v.getId(), Formato.dataHora(v.getData()), v.getClienteNome(),
                    v.getQuantidadeItens(), v.getTotal(), v.getFormaPagamento().toString()});
        }
        Tabelas.ajustarColunas(tabelaHistorico);
    }

    private void adicionarItem() {
        Produto p = (Produto) comboProduto.getSelectedItem();
        if (p == null) {
            Dialogos.aviso(this, "Cadastre um produto antes de vender.");
            return;
        }
        int q = (Integer) quantidade.getValue();
        int jaNoCarrinho = 0;
        Item existente = null;
        for (Item i : carrinho) {
            if (i.getProdutoId() == p.getId()) {
                jaNoCarrinho += i.getQuantidade();
                existente = i;
            }
        }
        if (jaNoCarrinho + q > p.getEstoque()) {
            Dialogos.aviso(this, "Estoque insuficiente de \"" + p.getNome() + "\".\nDisponível: " + p.getEstoque()
                    + " (já no carrinho: " + jaNoCarrinho + ").");
            return;
        }
        if (existente != null) existente.setQuantidade(existente.getQuantidade() + q);
        else carrinho.add(Item.deVenda(p, q));
        atualizarCarrinho();
    }

    private void removerItem() {
        int visivel = tabelaCarrinho.getSelectedRow();
        if (visivel < 0) {
            Dialogos.aviso(this, "Selecione um item do carrinho.");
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

    private void finalizarVenda() {
        try {
            ResultadoVenda r = sistema.vendas().registrar((Cliente) comboCliente.getSelectedItem(),
                    (FormaPagamento) comboPagamento.getSelectedItem(), new ArrayList<>(carrinho));
            String aviso = "";
            try {
                File arquivo = sistema.faturas().salvar(r.getVenda());
                aviso = "\n\nArquivo gravado em: " + arquivo.getPath();
            } catch (IOException e) {
                Dialogos.erro(this, "A venda foi registrada, mas não foi possível gravar o arquivo da fatura:\n" + e.getMessage());
            }
            carrinho.clear();
            atualizarCarrinho();
            recarregar();
            Dialogos.mostrarTexto(this, "Fatura nº " + r.getVenda().getId(),
                    sistema.faturas().gerarTexto(r.getVenda()) + aviso);
            if (!r.getAlertas().isEmpty()) {
                JOptionPane.showMessageDialog(this, String.join("\n\n", r.getAlertas()),
                        "Alerta de estoque mínimo", JOptionPane.WARNING_MESSAGE);
            }
        } catch (RegraNegocioException e) {
            Dialogos.aviso(this, e.getMessage());
        }
    }

    private Venda vendaSelecionada() {
        int visivel = tabelaHistorico.getSelectedRow();
        if (visivel < 0) {
            Dialogos.aviso(this, "Selecione uma venda no histórico.");
            return null;
        }
        return vendasExibidas.get(tabelaHistorico.convertRowIndexToModel(visivel));
    }

    private void verFatura() {
        Venda v = vendaSelecionada();
        if (v != null) Dialogos.mostrarTexto(this, "Fatura nº " + v.getId(), sistema.faturas().gerarTexto(v));
    }

    private void alterarPagamento() {
        Venda v = vendaSelecionada();
        if (v == null) return;
        Object nova = JOptionPane.showInputDialog(this, "Nova forma de pagamento da venda nº " + v.getId() + ":",
                "Alterar pagamento", JOptionPane.QUESTION_MESSAGE, null, FormaPagamento.values(), v.getFormaPagamento());
        if (nova == null) return;
        try {
            sistema.vendas().alterarFormaPagamento(v.getId(), (FormaPagamento) nova);
            recarregar();
        } catch (RegraNegocioException e) {
            Dialogos.erro(this, e.getMessage());
        }
    }

    private void cancelarVenda() {
        Venda v = vendaSelecionada();
        if (v == null) return;
        if (!Dialogos.confirmar(this, "Cancelar a venda nº " + v.getId() + " (" + Formato.moeda(v.getTotal())
                + ")?\nOs itens voltarão ao estoque.")) return;
        try {
            sistema.vendas().cancelar(v.getId());
            recarregar();
        } catch (RegraNegocioException e) {
            Dialogos.erro(this, e.getMessage());
        }
    }
}
