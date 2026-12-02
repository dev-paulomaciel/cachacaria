package cachacaria.view;

import cachacaria.util.Formato;

import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.Color;
import java.awt.Component;
import java.util.function.IntPredicate;

final class Tabelas {
    private Tabelas() { }

    static DefaultTableModel modelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int linha, int coluna) { return false; }

            @Override
            public Class<?> getColumnClass(int coluna) {
                if (getRowCount() > 0 && getValueAt(0, coluna) != null) return getValueAt(0, coluna).getClass();
                return Object.class;
            }
        };
    }

    static JTable tabela(DefaultTableModel modelo, IntPredicate destaque) {
        JTable t = new JTable(modelo);
        t.setAutoCreateRowSorter(true);
        t.setRowHeight(24);
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        Renderizador r = new Renderizador(destaque);
        for (Class<?> c : new Class<?>[]{Object.class, Number.class, Integer.class, Double.class, Long.class}) {
            t.setDefaultRenderer(c, r);
        }
        return t;
    }

    static void ajustarColunas(JTable t) {
        for (int c = 0; c < t.getColumnCount(); c++) {
            TableColumn coluna = t.getColumnModel().getColumn(c);
            TableCellRenderer cabecalho = t.getTableHeader().getDefaultRenderer();
            int largura = cabecalho.getTableCellRendererComponent(t, coluna.getHeaderValue(), false, false, -1, c)
                    .getPreferredSize().width;
            for (int r = 0; r < t.getRowCount(); r++) {
                largura = Math.max(largura, t.prepareRenderer(t.getCellRenderer(r, c), r, c).getPreferredSize().width);
            }
            coluna.setPreferredWidth(Math.min(largura + 24, 460));
        }
    }

    private static class Renderizador extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;
        private final IntPredicate destaque;

        Renderizador(IntPredicate destaque) { this.destaque = destaque; }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean selecionada,
                                                       boolean foco, int linha, int coluna) {
            Object exibido = (valor instanceof Double) ? Formato.moeda((Double) valor) : valor;
            Component c = super.getTableCellRendererComponent(t, exibido, selecionada, foco, linha, coluna);
            setHorizontalAlignment(valor instanceof Number ? SwingConstants.RIGHT : SwingConstants.LEFT);
            if (!selecionada) {
                boolean vermelho = destaque != null && destaque.test(t.convertRowIndexToModel(linha));
                c.setForeground(vermelho ? new Color(180, 30, 30) : t.getForeground());
            }
            return c;
        }
    }
}
