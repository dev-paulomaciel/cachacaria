package cachacaria.view;

import cachacaria.model.Acessorio;
import cachacaria.model.Bebida;
import cachacaria.model.Cachaca;
import cachacaria.model.Licor;
import cachacaria.model.Produto;
import cachacaria.model.TipoCachaca;
import cachacaria.util.Formato;

import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.Window;
import java.util.ArrayList;
import java.util.List;

public class ProdutoDialog extends FormDialog<Produto> {
    private static final long serialVersionUID = 1L;

    private final Produto existente;
    private final JComboBox<String> tipo = new JComboBox<>(new String[]{"Cachaça", "Licor", "Acessório"});
    private final JTextField nome = new JTextField(22);
    private final JTextField custo = new JTextField();
    private final JTextField venda = new JTextField();
    private final JTextField estoque = new JTextField("0");
    private final JTextField minimo = new JTextField("5");
    private final JTextField volume = new JTextField("700");
    private final JTextField teor = new JTextField("40");
    private final JComboBox<TipoCachaca> tipoCachaca = new JComboBox<>(TipoCachaca.values());
    private final JTextField madeira = new JTextField();
    private final JTextField anos = new JTextField("0");
    private final JTextField alambique = new JTextField();
    private final JTextField lote = new JTextField();
    private final JTextField sabor = new JTextField();
    private final JTextField tipoAcessorio = new JTextField();
    private final JTextField material = new JTextField();

    private final List<JComponent> grupoBebida = new ArrayList<>();
    private final List<JComponent> grupoCachaca = new ArrayList<>();
    private final List<JComponent> grupoLicor = new ArrayList<>();
    private final List<JComponent> grupoAcessorio = new ArrayList<>();

    public ProdutoDialog(Window dono, Produto existente, Acao<Produto> acao) {
        super(dono, existente == null ? "Novo produto" : "Editar produto", acao);
        this.existente = existente;

        adicionar("Tipo de produto:", tipo);
        adicionar("Nome:", nome);
        adicionar("Preço de custo (R$):", custo);
        adicionar("Preço de venda (R$):", venda);
        adicionar("Estoque atual:", estoque);
        adicionar("Estoque mínimo:", minimo);
        registrar(grupoBebida, adicionar("Volume (ml):", volume), volume);
        registrar(grupoBebida, adicionar("Teor alcoólico (% vol.):", teor), teor);
        registrar(grupoCachaca, adicionar("Classificação:", tipoCachaca), tipoCachaca);
        registrar(grupoCachaca, adicionar("Madeira do envelhecimento:", madeira), madeira);
        registrar(grupoCachaca, adicionar("Anos de envelhecimento:", anos), anos);
        registrar(grupoCachaca, adicionar("Alambique:", alambique), alambique);
        registrar(grupoCachaca, adicionar("Lote:", lote), lote);
        registrar(grupoLicor, adicionar("Sabor:", sabor), sabor);
        registrar(grupoAcessorio, adicionar("Tipo (copo, kit...):", tipoAcessorio), tipoAcessorio);
        registrar(grupoAcessorio, adicionar("Material:", material), material);

        tipo.addActionListener(e -> atualizarVisibilidade());
        if (existente != null) {
            preencher();
            tipo.setEnabled(false);
        }
        montar();
        atualizarVisibilidade();
        setLocationRelativeTo(getOwner());
    }

    private static void registrar(List<JComponent> grupo, JLabel rotulo, JComponent campo) {
        grupo.add(rotulo);
        grupo.add(campo);
    }

    private static void mostrar(List<JComponent> grupo, boolean visivel) {
        for (JComponent c : grupo) c.setVisible(visivel);
    }

    private void atualizarVisibilidade() {
        int t = tipo.getSelectedIndex();
        mostrar(grupoBebida, t < 2);
        mostrar(grupoCachaca, t == 0);
        mostrar(grupoLicor, t == 1);
        mostrar(grupoAcessorio, t == 2);
        if (existente == null) teor.setText(t == 1 ? "20" : "40");
        pack();
    }

    private void preencher() {
        tipo.setSelectedIndex(existente instanceof Cachaca ? 0 : existente instanceof Licor ? 1 : 2);
        nome.setText(existente.getNome());
        custo.setText(Formato.numero(existente.getPrecoCusto()));
        venda.setText(Formato.numero(existente.getPrecoVenda()));
        estoque.setText(String.valueOf(existente.getEstoque()));
        minimo.setText(String.valueOf(existente.getEstoqueMinimo()));
        if (existente instanceof Bebida) {
            Bebida b = (Bebida) existente;
            volume.setText(String.valueOf(b.getVolumeMl()));
            teor.setText(Formato.numero(b.getTeorAlcoolico()));
        }
        if (existente instanceof Cachaca) {
            Cachaca c = (Cachaca) existente;
            tipoCachaca.setSelectedItem(c.getTipo());
            madeira.setText(c.getMadeira());
            anos.setText(String.valueOf(c.getAnosEnvelhecimento()));
            alambique.setText(c.getAlambique());
            lote.setText(c.getLote());
        }
        if (existente instanceof Licor) sabor.setText(((Licor) existente).getSabor());
        if (existente instanceof Acessorio) {
            Acessorio a = (Acessorio) existente;
            tipoAcessorio.setText(a.getTipoAcessorio());
            material.setText(a.getMaterial());
        }
    }

    private void lerBebida(Bebida b) {
        b.setVolumeMl(inteiro(volume, "Volume"));
        b.setTeorAlcoolico(numero(teor, "Teor alcoólico"));
    }

    @Override
    protected Produto construir() {
        Produto p;
        int t = tipo.getSelectedIndex();
        if (t == 0) {
            Cachaca c = new Cachaca();
            c.setTipo((TipoCachaca) tipoCachaca.getSelectedItem());
            c.setMadeira(texto(madeira));
            c.setAnosEnvelhecimento(inteiro(anos, "Anos de envelhecimento"));
            c.setAlambique(texto(alambique));
            c.setLote(texto(lote));
            lerBebida(c);
            p = c;
        } else if (t == 1) {
            Licor l = new Licor();
            l.setSabor(texto(sabor));
            lerBebida(l);
            p = l;
        } else {
            Acessorio a = new Acessorio();
            a.setTipoAcessorio(texto(tipoAcessorio));
            a.setMaterial(texto(material));
            p = a;
        }
        p.setNome(texto(nome));
        p.setPrecoCusto(numero(custo, "Preço de custo"));
        p.setPrecoVenda(numero(venda, "Preço de venda"));
        p.setEstoque(inteiro(estoque, "Estoque atual"));
        p.setEstoqueMinimo(inteiro(minimo, "Estoque mínimo"));
        if (existente != null) { p.setId(existente.getId()); p.setImagem(existente.getImagem()); }
        return p;
    }
}
