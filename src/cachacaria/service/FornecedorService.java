package cachacaria.service;

import cachacaria.dao.Repositorio;
import cachacaria.model.Fornecedor;
import cachacaria.util.Validador;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FornecedorService {
    private final Repositorio<Fornecedor> repo;

    public FornecedorService(Repositorio<Fornecedor> repo) { this.repo = repo; }

    public Fornecedor inserir(Fornecedor f) throws RegraNegocioException {
        validar(f);
        return repo.inserir(f);
    }

    public void modificar(Fornecedor f) throws RegraNegocioException {
        validar(f);
        if (repo.buscarPorId(f.getId()) == null) throw new RegraNegocioException("Fornecedor não encontrado.");
        repo.atualizar(f);
    }

    public void apagar(int id) throws RegraNegocioException {
        if (!repo.remover(id)) throw new RegraNegocioException("Fornecedor não encontrado.");
    }

    public Fornecedor buscarPorId(int id) { return repo.buscarPorId(id); }

    public List<Fornecedor> listar() {
        List<Fornecedor> l = repo.listar();
        l.sort(Comparator.comparing(f -> f.getNome().toLowerCase()));
        return l;
    }

    public List<Fornecedor> buscar(String termo) {
        if (termo == null || termo.trim().isEmpty()) return listar();
        String t = ProdutoService.normalizar(termo);
        String digitos = Validador.somenteDigitos(termo);
        List<Fornecedor> r = new ArrayList<>();
        for (Fornecedor f : listar()) {
            String alvo = ProdutoService.normalizar(f.getNome() + " " + nz(f.getCidade()));
            if (alvo.contains(t) || (!digitos.isEmpty() && Validador.somenteDigitos(f.getCnpj()).contains(digitos)))
                r.add(f);
        }
        return r;
    }

    private static String nz(String s) { return s == null ? "" : s; }

    private void validar(Fornecedor f) throws RegraNegocioException {
        if (f.getNome() == null || f.getNome().trim().isEmpty())
            throw new RegraNegocioException("O nome do fornecedor é obrigatório.");
        f.setNome(f.getNome().trim());
        if (!Validador.cnpjValido(f.getCnpj())) throw new RegraNegocioException("CNPJ inválido.");
        f.setCnpj(Validador.formatarCnpj(f.getCnpj()));
        for (Fornecedor outro : repo.listar()) {
            if (outro.getId() != f.getId() && outro.getCnpj().equals(f.getCnpj()))
                throw new RegraNegocioException("Já existe um fornecedor cadastrado com este CNPJ.");
        }
        if (f.getEmail() != null && !f.getEmail().trim().isEmpty() && !f.getEmail().contains("@"))
            throw new RegraNegocioException("E-mail inválido.");
    }
}
