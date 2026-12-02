package cachacaria.view;

import cachacaria.service.RegraNegocioException;
import cachacaria.util.Formato;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.time.DateTimeException;
import java.time.LocalDate;

public abstract class FormDialog<T> extends JDialog {
    private static final long serialVersionUID = 1L;

    private final JPanel campos = new JPanel(new GridBagLayout());
    private final Acao<T> acao;
    private int linha = 0;

    protected FormDialog(Window dono, String titulo, Acao<T> acao) {
        super(dono, titulo, ModalityType.APPLICATION_MODAL);
        this.acao = acao;
        campos.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
    }

    protected JLabel adicionar(String rotulo, JComponent componente) {
        JLabel l = new JLabel(rotulo);
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = linha++;
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        campos.add(l, c);
        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        campos.add(componente, c);
        return l;
    }

    protected void montar() {
        JButton salvar = new JButton("Salvar");
        JButton cancelar = new JButton("Cancelar");
        salvar.addActionListener(e -> salvar());
        cancelar.addActionListener(e -> dispose());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(cancelar);
        botoes.add(salvar);
        getRootPane().setDefaultButton(salvar);
        setLayout(new BorderLayout());
        add(campos, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);
        pack();
        setMinimumSize(new Dimension(440, 0));
        setLocationRelativeTo(getOwner());
    }

    private void salvar() {
        try {
            T objeto = construir();
            acao.executar(objeto);
            dispose();
        } catch (IllegalArgumentException | RegraNegocioException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Atenção", JOptionPane.WARNING_MESSAGE);
        }
    }

    protected abstract T construir();

    protected static String texto(JTextField f) { return f.getText().trim(); }

    protected static double numero(JTextField f, String nome) {
        try {
            return Formato.parseNumero(f.getText());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor inválido em \"" + nome + "\".");
        }
    }

    protected static int inteiro(JTextField f, String nome) {
        try {
            return Integer.parseInt(f.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Informe um número inteiro válido em \"" + nome + "\".");
        }
    }

    protected static LocalDate data(JTextField f, String nome) {
        try {
            return Formato.parseData(f.getText());
        } catch (DateTimeException e) {
            throw new IllegalArgumentException("Data inválida em \"" + nome + "\" (use dd/mm/aaaa).");
        }
    }
}
