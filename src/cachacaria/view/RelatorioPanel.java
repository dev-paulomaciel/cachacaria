package cachacaria.view;

import cachacaria.Sistema;
import cachacaria.model.Produto;
import cachacaria.service.Ranking;
import cachacaria.service.RelatorioService;
import cachacaria.util.Formato;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

public class RelatorioPanel extends JPanel implements Atualizavel {
    private static final long serialVersionUID = 1L;
    private static final Locale BR = new Locale("pt", "BR");

    private final transient Sistema sistema;
    private final JComboBox<String> comboMes = new JComboBox<>();
    private final JSpinner spinnerAno;
    private final JCheckBox todoPeriodo = new JCheckBox("Considerar todo o período");
    private final JTextArea saida = new JTextArea();

    public RelatorioPanel(Sistema sistema) {
        super(new BorderLayout(8, 8));
        this.sistema = sistema;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (Month m : Month.values()) {
            String nome = m.getDisplayName(TextStyle.FULL, BR);
            comboMes.addItem(Character.toUpperCase(nome.charAt(0)) + nome.substring(1));
        }
        YearMonth agora = YearMonth.now();
        comboMes.setSelectedIndex(agora.getMonthValue() - 1);
        spinnerAno = new JSpinner(new SpinnerNumberModel(agora.getYear(), 2000, 2100, 1));
        spinnerAno.setEditor(new JSpinner.NumberEditor(spinnerAno, "#"));
        todoPeriodo.addActionListener(e -> {
            comboMes.setEnabled(!todoPeriodo.isSelected());
            spinnerAno.setEnabled(!todoPeriodo.isSelected());
        });

        JButton gerar = new JButton("Gerar relatório");
        gerar.addActionListener(e -> recarregar());
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(new JLabel("Mês:"));
        topo.add(comboMes);
        topo.add(new JLabel("Ano:"));
        topo.add(spinnerAno);
        topo.add(todoPeriodo);
        topo.add(gerar);

        saida.setEditable(false);
        saida.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        saida.setMargin(new java.awt.Insets(8, 8, 8, 8));
        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(saida), BorderLayout.CENTER);
        recarregar();
    }

    @Override
    public void recarregar() {
        YearMonth mes = todoPeriodo.isSelected() ? null
                : YearMonth.of((Integer) spinnerAno.getValue(), comboMes.getSelectedIndex() + 1);
        saida.setText(montar(mes));
        saida.setCaretPosition(0);
    }

    private String montar(YearMonth mes) {
        RelatorioService r = sistema.relatorios();
        StringBuilder sb = new StringBuilder();
        String periodo = mes == null ? "TODO O PERÍODO"
                : comboMes.getSelectedItem().toString().toUpperCase() + "/" + mes.getYear();
        sb.append("RELATÓRIO GERENCIAL - ").append(periodo).append("\n");
        sb.append("==============================================================\n\n");

        sb.append(String.format("Quantidade de vendas ........: %d%n", r.quantidadeVendas(mes)));
        sb.append(String.format("Total de vendas .............: %s%n", Formato.moeda(r.totalVendas(mes))));
        sb.append(String.format("Total de compras ............: %s%n", Formato.moeda(r.totalCompras(mes))));
        sb.append(String.format("Lucro bruto estimado ........: %s%n", Formato.moeda(r.lucroBruto(mes))));
        sb.append(String.format("Ticket médio por venda ......: %s%n%n", Formato.moeda(r.ticketMedio(mes))));

        List<Ranking> produtos = r.rankingProdutos(mes);
        if (r.quantidadeVendas(mes) == 0 || produtos.isEmpty()) {
            sb.append("Nenhuma venda no período.\n\n");
        } else {
            Ranking mais = produtos.get(0);
            Ranking menos = produtos.get(produtos.size() - 1);
            sb.append("Produto mais vendido ........: ").append(mais.getNome()).append(" (")
                    .append(mais.getQuantidade()).append(" un., ").append(Formato.moeda(mais.getValor())).append(")\n");
            sb.append("Produto menos vendido .......: ").append(menos.getNome()).append(" (")
                    .append(menos.getQuantidade()).append(" un.)\n");
            List<Ranking> clientes = r.rankingClientes(mes);
            Ranking melhor = clientes.get(0);
            sb.append("Melhor cliente ..............: ").append(melhor.getNome()).append(" (")
                    .append(melhor.getQuantidade()).append(melhor.getQuantidade() == 1 ? " compra, " : " compras, ")
                    .append(Formato.moeda(melhor.getValor())).append(")\n");
            Ranking dia = r.rankingDias(mes).get(0);
            sb.append("Dia com mais vendas .........: ").append(dia.getNome()).append(" (")
                    .append(dia.getQuantidade()).append(dia.getQuantidade() == 1 ? " venda, " : " vendas, ")
                    .append(Formato.moeda(dia.getValor())).append(")\n\n");

            sb.append("RANKING DE PRODUTOS (unidades vendidas)\n--------------------------------------------------------------\n");
            int pos = 1;
            for (Ranking p : produtos) {
                sb.append(String.format("%2d. %-34.34s %5d un. %14s%n", pos++, p.getNome(), p.getQuantidade(),
                        Formato.moeda(p.getValor())));
            }
            sb.append("\nRANKING DE CLIENTES (valor gasto)\n--------------------------------------------------------------\n");
            pos = 1;
            for (Ranking c : clientes) {
                sb.append(String.format("%2d. %-34.34s %5d     %14s%n", pos++, c.getNome(), c.getQuantidade(),
                        Formato.moeda(c.getValor())));
            }
            sb.append("\nVENDAS POR DIA\n--------------------------------------------------------------\n");
            for (Ranking d : r.rankingDias(mes)) {
                sb.append(String.format("    %-12s %3d venda(s) %14s%n", d.getNome(), d.getQuantidade(),
                        Formato.moeda(d.getValor())));
            }
            sb.append('\n');
        }

        sb.append("PRODUTOS COM ESTOQUE ABAIXO DO MÍNIMO\n--------------------------------------------------------------\n");
        List<Produto> baixos = r.produtosEstoqueBaixo();
        if (baixos.isEmpty()) sb.append("    Nenhum. Estoques em dia!\n");
        for (Produto p : baixos) {
            sb.append(String.format("    %-34.34s estoque %3d (mín. %d)%n", p.getNome(), p.getEstoque(), p.getEstoqueMinimo()));
        }
        return sb.toString();
    }
}
