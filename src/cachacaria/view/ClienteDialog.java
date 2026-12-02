package cachacaria.view;

import cachacaria.model.Cliente;
import cachacaria.util.Formato;

import javax.swing.JTextField;
import java.awt.Window;

public class ClienteDialog extends FormDialog<Cliente> {
    private static final long serialVersionUID = 1L;

    private final Cliente existente;
    private final JTextField nome = new JTextField(24);
    private final JTextField cpf = new JTextField();
    private final JTextField telefone = new JTextField();
    private final JTextField email = new JTextField();
    private final JTextField nascimento = new JTextField();

    public ClienteDialog(Window dono, Cliente existente, Acao<Cliente> acao) {
        super(dono, existente == null ? "Novo cliente" : "Editar cliente", acao);
        this.existente = existente;
        adicionar("Nome:", nome);
        adicionar("CPF:", cpf);
        adicionar("Telefone:", telefone);
        adicionar("E-mail:", email);
        adicionar("Nascimento (dd/mm/aaaa):", nascimento);
        if (existente != null) {
            nome.setText(existente.getNome());
            cpf.setText(existente.getCpf());
            telefone.setText(existente.getTelefone());
            email.setText(existente.getEmail());
            nascimento.setText(Formato.data(existente.getDataNascimento()));
        }
        montar();
    }

    @Override
    protected Cliente construir() {
        Cliente c = new Cliente();
        c.setNome(texto(nome));
        c.setCpf(texto(cpf));
        c.setTelefone(texto(telefone));
        c.setEmail(texto(email));
        c.setDataNascimento(data(nascimento, "Nascimento"));
        if (existente != null) c.setId(existente.getId());
        return c;
    }
}
