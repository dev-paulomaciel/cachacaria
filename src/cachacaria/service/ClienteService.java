package cachacaria.service;

import cachacaria.dao.Repositorio;
import cachacaria.model.Cliente;
import cachacaria.util.Config;
import cachacaria.util.Validador;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ClienteService {
    private final Repositorio<Cliente> repo;

    public ClienteService(Repositorio<Cliente> repo) { this.repo = repo; }

    public Cliente inserir(Cliente c) throws RegraNegocioException {
        validar(c);
        return repo.inserir(c);
    }

    public void modificar(Cliente c) throws RegraNegocioException {
        validar(c);
        if (repo.buscarPorId(c.getId()) == null) throw new RegraNegocioException("Cliente não encontrado.");
        repo.atualizar(c);
    }

    public void apagar(int id) throws RegraNegocioException {
        if (!repo.remover(id)) throw new RegraNegocioException("Cliente não encontrado.");
    }

    public Cliente buscarPorId(int id) { return repo.buscarPorId(id); }

    public List<Cliente> listar() {
        List<Cliente> l = repo.listar();
        l.sort(Comparator.comparing(c -> c.getNome().toLowerCase()));
        return l;
    }

    public List<Cliente> buscar(String termo) {
        if (termo == null || termo.trim().isEmpty()) return listar();
        String t = ProdutoService.normalizar(termo);
        String digitos = Validador.somenteDigitos(termo);
        List<Cliente> r = new ArrayList<>();
        for (Cliente c : listar()) {
            String alvo = ProdutoService.normalizar(c.getNome() + " " + nz(c.getEmail()));
            boolean achou = alvo.contains(t)
                    || (!digitos.isEmpty() && (Validador.somenteDigitos(c.getCpf()).contains(digitos)
                    || Validador.somenteDigitos(c.getTelefone()).contains(digitos)));
            if (achou) r.add(c);
        }
        return r;
    }

    private static String nz(String s) { return s == null ? "" : s; }

    private void validar(Cliente c) throws RegraNegocioException {
        if (c.getNome() == null || c.getNome().trim().isEmpty())
            throw new RegraNegocioException("O nome do cliente é obrigatório.");
        c.setNome(c.getNome().trim());
        if (Validador.somenteDigitos(c.getCpf()).length() != 11)
            throw new RegraNegocioException("CPF inválido. Informe os 11 dígitos.");
        if (Config.VALIDAR_DIGITOS_CPF && !Validador.cpfValido(c.getCpf()))
            throw new RegraNegocioException("CPF inválido. Confira os números digitados.");
        c.setCpf(Validador.formatarCpf(c.getCpf()));
        for (Cliente outro : repo.listar()) {
            if (outro.getId() != c.getId() && outro.getCpf().equals(c.getCpf()))
                throw new RegraNegocioException("Já existe um cliente cadastrado com este CPF.");
        }
        if (c.getDataNascimento() == null) throw new RegraNegocioException("Informe a data de nascimento.");
        if (c.getDataNascimento().isAfter(LocalDate.now()))
            throw new RegraNegocioException("A data de nascimento não pode estar no futuro.");
        String tel = c.getTelefone() == null ? "" : c.getTelefone().trim();
        if (!tel.isEmpty()) {
            if (!Validador.telefoneValido(tel))
                throw new RegraNegocioException("Telefone inválido. Informe DDD + 9 dígitos, ex.: (81) 9 1234-5678.");
            tel = Validador.formatarTelefone(tel);
        }
        c.setTelefone(tel);
        String email = c.getEmail() == null ? "" : c.getEmail().trim();
        if (!email.isEmpty()) {
            if (!email.contains("@")) throw new RegraNegocioException("E-mail inválido.");
            for (Cliente outro : repo.listar()) {
                if (outro.getId() != c.getId() && outro.getEmail() != null && outro.getEmail().trim().equalsIgnoreCase(email))
                    throw new RegraNegocioException("Já existe um cliente cadastrado com este e-mail.");
            }
        }
        c.setEmail(email);
    }
}
