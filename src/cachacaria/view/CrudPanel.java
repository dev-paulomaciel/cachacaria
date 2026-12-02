package cachacaria.view;

import cachacaria.model.Entidade;
import cachacaria.service.RegraNegocioException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;

public abstract class CrudPanel<T extends Entidade> extends JPanel implements Atualizavel {
    private static final long serialVersionUID = 1L;

    private final DefaultTableModel modelo;
    private final JTable tabela;
    private final JTextField busca = new JTextField(22);
    private List<T> exibidos = new ArrayList<>();

    protected CrudPanel(String... colunas) {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        modelo = Tabelas.modelo(colunas);
        tabela = Tabelas.tabela(modelo, linha -> linha < exibidos.size() && destacar(exibidos.get(linha)));

        JButton novo = new JButton("Novo");
        JButton editar = new JButton("Editar");
        JButton excluir = new JButton("Excluir");
        JButton consultar = new JButton("Consultar");
        novo.addActionListener(e -> novo());
        editar.addActionListener(e -> editar());
        excluir.addActionListener(e -> excluir());
        consultar.addActionListener(e -> consultar());

        JPanel esquerda = new JPanel(new FlowLayout(FlowLayout.LEFT));
        esquerda.add(new JLabel("Buscar:"));
        esquerda.add(busca);
        JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        direita.add(consultar);
        direita.add(novo);
        direita.add(editar);
        direita.add(excluir);
        JPanel topo = new JPanel(new BorderLayout());
        topo.add(esquerda, BorderLayout.WEST);
        topo.add(direita, BorderLayout.EAST);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        busca.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { recarregar(); }
            @Override public void removeUpdate(DocumentEvent e) { recarregar(); }
            @Override public void changedUpdate(DocumentEvent e) { recarregar(); }
        });
    }

    protected abstract List<T> carregar(String filtro);
    protected abstract Object[] linha(T objeto);
    protected abstract FormDialog<T> criarFormulario(Window dono, T existente, Acao<T> acao);
    protected abstract void inserir(T objeto) throws RegraNegocioException;
    protected abstract void modificar(T objeto) throws RegraNegocioException;
    protected abstract void apagar(T objeto) throws RegraNegocioException;
    protected abstract String descrever(T objeto);

    protected boolean destacar(T objeto) { return false; }

    @Override
    public void recarregar() {
        exibidos = carregar(busca.getText().trim());
        modelo.setRowCount(0);
        for (T o : exibidos) modelo.addRow(linha(o));
        Tabelas.ajustarColunas(tabela);
    }

    private Window janela() { return SwingUtilities.getWindowAncestor(this); }

    private T selecionado() {
        int visivel = tabela.getSelectedRow();
        if (visivel < 0) {
            Dialogos.aviso(this, "Selecione um registro na tabela.");
            return null;
        }
        return exibidos.get(tabela.convertRowIndexToModel(visivel));
    }

    private void novo() {
        FormDialog<T> d = criarFormulario(janela(), null, obj -> inserir(obj));
        d.setVisible(true);
        recarregar();
    }

    private void editar() {
        T sel = selecionado();
        if (sel == null) return;
        FormDialog<T> d = criarFormulario(janela(), sel, obj -> modificar(obj));
        d.setVisible(true);
        recarregar();
    }

    private void excluir() {
        T sel = selecionado();
        if (sel == null) return;
        if (!Dialogos.confirmar(this, "Excluir o registro selecionado?\n\n" + descrever(sel))) return;
        try {
            apagar(sel);
            recarregar();
        } catch (RegraNegocioException e) {
            Dialogos.erro(this, e.getMessage());
        }
    }

    private void consultar() {
        T sel = selecionado();
        if (sel == null) return;
        Dialogos.mostrarTexto(this, "Detalhes", descrever(sel));
    }
}
