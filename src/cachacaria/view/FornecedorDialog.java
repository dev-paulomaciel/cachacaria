package cachacaria.view;

import cachacaria.model.Fornecedor;

import javax.swing.JTextField;
import java.awt.Window;

public class FornecedorDialog extends FormDialog<Fornecedor> {
    private static final long serialVersionUID = 1L;

    private final Fornecedor existente;
    private final JTextField nome = new JTextField(24);
    private final JTextField cnpj = new JTextField();
    private final JTextField telefone = new JTextField();
    private final JTextField email = new JTextField();
    private final JTextField cidade = new JTextField();

    public FornecedorDialog(Window dono, Fornecedor existente, Acao<Fornecedor> acao) {
        super(dono, existente == null ? "Novo fornecedor" : "Editar fornecedor", acao);
        this.existente = existente;
        adicionar("Nome:", nome);
        adicionar("CNPJ:", cnpj);
        adicionar("Telefone:", telefone);
        adicionar("E-mail:", email);
        adicionar("Cidade:", cidade);
        if (existente != null) {
            nome.setText(existente.getNome());
            cnpj.setText(existente.getCnpj());
            telefone.setText(existente.getTelefone());
            email.setText(existente.getEmail());
            cidade.setText(existente.getCidade());
        }
        montar();
    }

    @Override
    protected Fornecedor construir() {
        Fornecedor f = new Fornecedor();
        f.setNome(texto(nome));
        f.setCnpj(texto(cnpj));
        f.setTelefone(texto(telefone));
        f.setEmail(texto(email));
        f.setCidade(texto(cidade));
        if (existente != null) f.setId(existente.getId());
        return f;
    }
}
