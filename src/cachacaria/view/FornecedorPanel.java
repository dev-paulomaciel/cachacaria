package cachacaria.view;

import cachacaria.model.Fornecedor;
import cachacaria.service.FornecedorService;
import cachacaria.service.RegraNegocioException;

import java.awt.Window;
import java.util.List;

public class FornecedorPanel extends CrudPanel<Fornecedor> {
    private static final long serialVersionUID = 1L;

    private final transient FornecedorService service;

    public FornecedorPanel(FornecedorService service) {
        super("Cód.", "Nome", "CNPJ", "Telefone", "E-mail", "Cidade");
        this.service = service;
        recarregar();
    }

    @Override protected List<Fornecedor> carregar(String filtro) { return service.buscar(filtro); }

    @Override
    protected Object[] linha(Fornecedor f) {
        return new Object[]{f.getId(), f.getNome(), f.getCnpj(), f.getTelefone(), f.getEmail(), f.getCidade()};
    }

    @Override
    protected FormDialog<Fornecedor> criarFormulario(Window dono, Fornecedor existente, Acao<Fornecedor> acao) {
        return new FornecedorDialog(dono, existente, acao);
    }

    @Override protected void inserir(Fornecedor f) throws RegraNegocioException { service.inserir(f); }
    @Override protected void modificar(Fornecedor f) throws RegraNegocioException { service.modificar(f); }
    @Override protected void apagar(Fornecedor f) throws RegraNegocioException { service.apagar(f.getId()); }

    @Override
    protected String descrever(Fornecedor f) {
        return "Código: " + f.getId() + "\nNome: " + f.getNome() + "\nCNPJ: " + f.getCnpj()
                + "\nTelefone: " + f.getTelefone() + "\nE-mail: " + f.getEmail() + "\nCidade: " + f.getCidade();
    }
}
