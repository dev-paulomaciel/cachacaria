package cachacaria.service;

import cachacaria.dao.Repositorio;
import cachacaria.model.Bebida;
import cachacaria.model.Cachaca;
import cachacaria.model.Produto;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class ProdutoService {
    private final Repositorio<Produto> repo;

    public ProdutoService(Repositorio<Produto> repo) { this.repo = repo; }

    public Produto inserir(Produto p) throws RegraNegocioException {
        validar(p);
        return repo.inserir(p);
    }

    public void modificar(Produto p) throws RegraNegocioException {
        validar(p);
        if (repo.buscarPorId(p.getId()) == null) throw new RegraNegocioException("Produto não encontrado.");
        repo.atualizar(p);
    }

    public void apagar(int id) throws RegraNegocioException {
        if (!repo.remover(id)) throw new RegraNegocioException("Produto não encontrado.");
    }

    public Produto buscarPorId(int id) { return repo.buscarPorId(id); }

    public List<Produto> listar() {
        List<Produto> l = repo.listar();
        l.sort(Comparator.comparing(p -> p.getNome().toLowerCase()));
        return l;
    }

    public List<Produto> buscar(String termo) {
        if (termo == null || termo.trim().isEmpty()) return listar();
        String t = normalizar(termo);
        List<Produto> r = new ArrayList<>();
        for (Produto p : listar()) {
            String alvo = normalizar(p.getNome() + " " + p.getCategoria() + " " + p.getDetalhes());
            if (alvo.contains(t)) r.add(p);
        }
        return r;
    }

    public List<Produto> listarEstoqueBaixo() {
        List<Produto> r = new ArrayList<>();
        for (Produto p : listar()) if (p.isEstoqueBaixo()) r.add(p);
        return r;
    }

    void persistir(Produto p) { repo.atualizar(p); }

    static String normalizar(String s) {
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase();
    }

    private void validar(Produto p) throws RegraNegocioException {
        if (p.getNome() == null || p.getNome().trim().isEmpty())
            throw new RegraNegocioException("O nome do produto é obrigatório.");
        p.setNome(p.getNome().trim());
        if (p.getPrecoCusto() < 0) throw new RegraNegocioException("O preço de custo não pode ser negativo.");
        if (p.getPrecoVenda() <= 0) throw new RegraNegocioException("O preço de venda deve ser maior que zero.");
        if (p.getEstoque() < 0) throw new RegraNegocioException("O estoque não pode ser negativo.");
        if (p.getEstoqueMinimo() < 0) throw new RegraNegocioException("O estoque mínimo não pode ser negativo.");
        if (p instanceof Bebida) {
            Bebida b = (Bebida) p;
            if (b.getVolumeMl() <= 0) throw new RegraNegocioException("O volume deve ser maior que zero.");
            if (b.getTeorAlcoolico() < 0 || b.getTeorAlcoolico() > 100)
                throw new RegraNegocioException("O teor alcoólico deve estar entre 0 e 100%.");
        }
        if (p instanceof Cachaca) {
            Cachaca c = (Cachaca) p;
            if (c.getAnosEnvelhecimento() < 0)
                throw new RegraNegocioException("Os anos de envelhecimento não podem ser negativos.");
            if (c.getTipo() == null) throw new RegraNegocioException("Informe o tipo da cachaça.");
        }
    }
}
