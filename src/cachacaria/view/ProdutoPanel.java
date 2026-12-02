package cachacaria.view;

import cachacaria.model.Produto;
import cachacaria.service.ProdutoService;
import cachacaria.service.RegraNegocioException;
import cachacaria.util.Formato;

import java.awt.Window;
import java.util.List;

public class ProdutoPanel extends CrudPanel<Produto> {
    private static final long serialVersionUID = 1L;

    private final transient ProdutoService service;

    public ProdutoPanel(ProdutoService service) {
        super("Cód.", "Categoria", "Nome", "Detalhes", "Custo", "Preço", "Estoque", "Mínimo");
        this.service = service;
        recarregar();
    }

    @Override protected List<Produto> carregar(String filtro) { return service.buscar(filtro); }

    @Override
    protected Object[] linha(Produto p) {
        return new Object[]{p.getId(), p.getCategoria(), p.getNome(), p.getDetalhes(),
                p.getPrecoCusto(), p.getPrecoVenda(), p.getEstoque(), p.getEstoqueMinimo()};
    }

    @Override
    protected FormDialog<Produto> criarFormulario(Window dono, Produto existente, Acao<Produto> acao) {
        return new ProdutoDialog(dono, existente, acao);
    }

    @Override protected void inserir(Produto p) throws RegraNegocioException { service.inserir(p); }
    @Override protected void modificar(Produto p) throws RegraNegocioException { service.modificar(p); }
    @Override protected void apagar(Produto p) throws RegraNegocioException { service.apagar(p.getId()); }

    @Override protected boolean destacar(Produto p) { return p.isEstoqueBaixo(); }

    @Override
    protected String descrever(Produto p) {
        return "Código: " + p.getId() + "\nCategoria: " + p.getCategoria() + "\nNome: " + p.getNome()
                + "\nDetalhes: " + p.getDetalhes()
                + "\nPreço de custo: " + Formato.moeda(p.getPrecoCusto())
                + "\nPreço de venda: " + Formato.moeda(p.getPrecoVenda())
                + "\nEstoque: " + p.getEstoque() + " (mínimo " + p.getEstoqueMinimo() + ")"
                + (p.isEstoqueBaixo() ? "\n*** ESTOQUE ABAIXO DO MÍNIMO ***" : "");
    }
}
