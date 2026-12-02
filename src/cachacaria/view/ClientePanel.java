package cachacaria.view;

import cachacaria.model.Cliente;
import cachacaria.service.ClienteService;
import cachacaria.service.RegraNegocioException;
import cachacaria.util.Formato;

import java.awt.Window;
import java.util.List;

public class ClientePanel extends CrudPanel<Cliente> {
    private static final long serialVersionUID = 1L;

    private final transient ClienteService service;

    public ClientePanel(ClienteService service) {
        super("Cód.", "Nome", "CPF", "Telefone", "E-mail", "Nascimento", "Idade");
        this.service = service;
        recarregar();
    }

    @Override protected List<Cliente> carregar(String filtro) { return service.buscar(filtro); }

    @Override
    protected Object[] linha(Cliente c) {
        return new Object[]{c.getId(), c.getNome(), c.getCpf(), c.getTelefone(), c.getEmail(),
                Formato.data(c.getDataNascimento()), c.getIdade()};
    }

    @Override
    protected FormDialog<Cliente> criarFormulario(Window dono, Cliente existente, Acao<Cliente> acao) {
        return new ClienteDialog(dono, existente, acao);
    }

    @Override protected void inserir(Cliente c) throws RegraNegocioException { service.inserir(c); }
    @Override protected void modificar(Cliente c) throws RegraNegocioException { service.modificar(c); }
    @Override protected void apagar(Cliente c) throws RegraNegocioException { service.apagar(c.getId()); }

    @Override protected boolean destacar(Cliente c) { return !c.isMaiorDeIdade(); }

    @Override
    protected String descrever(Cliente c) {
        return "Código: " + c.getId() + "\nNome: " + c.getNome() + "\nCPF: " + c.getCpf()
                + "\nTelefone: " + c.getTelefone() + "\nE-mail: " + c.getEmail()
                + "\nNascimento: " + Formato.data(c.getDataNascimento()) + " (" + c.getIdade() + " anos)"
                + (c.isMaiorDeIdade() ? "" : "\n*** MENOR DE IDADE: não pode comprar bebida alcoólica ***");
    }
}
