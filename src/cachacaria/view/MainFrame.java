package cachacaria.view;

import cachacaria.Sistema;
import cachacaria.service.RegraNegocioException;
import cachacaria.util.Config;
import cachacaria.util.DadosExemplo;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JTabbedPane;
import java.awt.Component;

public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final JTabbedPane abas = new JTabbedPane();

    public MainFrame(Sistema sistema) {
        super(Config.TITULO_SISTEMA);
        this.sistema = sistema;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 720);
        setLocationRelativeTo(null);

        abas.addTab("Vendas", new VendaPanel(sistema));
        abas.addTab("Compras", new CompraPanel(sistema));
        abas.addTab("Produtos", new ProdutoPanel(sistema.produtos()));
        abas.addTab("Clientes", new ClientePanel(sistema.clientes()));
        abas.addTab("Fornecedores", new FornecedorPanel(sistema.fornecedores()));
        abas.addTab("Relatórios", new RelatorioPanel(sistema));
        abas.addChangeListener(e -> {
            Component c = abas.getSelectedComponent();
            if (c instanceof Atualizavel) ((Atualizavel) c).recarregar();
        });

        setJMenuBar(criarMenu());
        add(abas);
    }

    private JMenuBar criarMenu() {
        JMenu arquivo = new JMenu("Arquivo");
        JMenuItem exemplo = new JMenuItem("Carregar dados de exemplo");
        JMenuItem sair = new JMenuItem("Sair");
        exemplo.addActionListener(e -> carregarExemplos());
        sair.addActionListener(e -> dispose());
        arquivo.add(exemplo);
        arquivo.addSeparator();
        arquivo.add(sair);

        JMenu ajuda = new JMenu("Ajuda");
        JMenuItem sobre = new JMenuItem("Sobre");
        sobre.addActionListener(e -> Dialogos.info(this, "Sobre",
                Config.NOME_LOJA + "\nSistema de gestão para loja de cachaça\n\n"
                        + "Projeto de Programação Orientada a Objetos - Java, Swing,\n"
                        + "arquitetura em camadas e persistência por serialização."));
        ajuda.add(sobre);

        JMenuBar barra = new JMenuBar();
        barra.add(arquivo);
        barra.add(ajuda);
        return barra;
    }

    public void carregarExemplos() {
        if (!sistema.produtos().listar().isEmpty()
                && !Dialogos.confirmar(this, "Já existem dados cadastrados. Adicionar os dados de exemplo mesmo assim?"))
            return;
        try {
            DadosExemplo.carregar(sistema);
            atualizarTudo();
            Dialogos.info(this, "Dados de exemplo", "Dados de exemplo carregados com sucesso.");
        } catch (RegraNegocioException e) {
            Dialogos.erro(this, "Não foi possível carregar os exemplos:\n" + e.getMessage());
            atualizarTudo();
        }
    }

    private void atualizarTudo() {
        for (int i = 0; i < abas.getTabCount(); i++) {
            Component c = abas.getComponentAt(i);
            if (c instanceof Atualizavel) ((Atualizavel) c).recarregar();
        }
    }
}
