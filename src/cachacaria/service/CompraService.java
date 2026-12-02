package cachacaria.service;

import cachacaria.dao.Repositorio;
import cachacaria.model.Compra;
import cachacaria.model.Fornecedor;
import cachacaria.model.Item;
import cachacaria.model.Produto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CompraService {
    private final Repositorio<Compra> repo;
    private final ProdutoService produtos;

    public CompraService(Repositorio<Compra> repo, ProdutoService produtos) {
        this.repo = repo;
        this.produtos = produtos;
    }

    public Compra registrar(Fornecedor fornecedor, List<Item> itens) throws RegraNegocioException {
        if (fornecedor == null) throw new RegraNegocioException("Selecione um fornecedor.");
        if (itens == null || itens.isEmpty()) throw new RegraNegocioException("Adicione pelo menos um item à compra.");
        for (Item i : itens) {
            if (produtos.buscarPorId(i.getProdutoId()) == null)
                throw new RegraNegocioException("Produto não encontrado: " + i.getProdutoNome() + ".");
            if (i.getQuantidade() <= 0) throw new RegraNegocioException("As quantidades devem ser maiores que zero.");
            if (i.getPrecoUnitario() < 0) throw new RegraNegocioException("O custo não pode ser negativo.");
        }
        for (Item i : itens) {
            Produto p = produtos.buscarPorId(i.getProdutoId());
            p.setEstoque(p.getEstoque() + i.getQuantidade());
            p.setPrecoCusto(i.getCustoUnitario());
            produtos.persistir(p);
        }
        Compra c = new Compra();
        c.setData(LocalDateTime.now());
        c.setFornecedorId(fornecedor.getId());
        c.setFornecedorNome(fornecedor.getNome());
        c.setItens(new ArrayList<>(itens));
        return repo.inserir(c);
    }

    public void cancelar(int id) throws RegraNegocioException {
        Compra c = repo.buscarPorId(id);
        if (c == null) throw new RegraNegocioException("Compra não encontrada.");
        Map<Integer, Integer> retirar = new LinkedHashMap<>();
        for (Item i : c.getItens()) retirar.merge(i.getProdutoId(), i.getQuantidade(), Integer::sum);
        for (Map.Entry<Integer, Integer> e : retirar.entrySet()) {
            Produto p = produtos.buscarPorId(e.getKey());
            if (p != null && p.getEstoque() < e.getValue())
                throw new RegraNegocioException("Não é possível cancelar: parte das unidades de \"" + p.getNome()
                        + "\" já foi vendida (estoque atual " + p.getEstoque() + ", a retirar " + e.getValue() + ").");
        }
        for (Map.Entry<Integer, Integer> e : retirar.entrySet()) {
            Produto p = produtos.buscarPorId(e.getKey());
            if (p != null) {
                p.setEstoque(p.getEstoque() - e.getValue());
                produtos.persistir(p);
            }
        }
        repo.remover(id);
    }

    public void alterarFornecedor(int id, Fornecedor novo) throws RegraNegocioException {
        Compra c = repo.buscarPorId(id);
        if (c == null) throw new RegraNegocioException("Compra não encontrada.");
        if (novo == null) throw new RegraNegocioException("Selecione um fornecedor.");
        c.setFornecedorId(novo.getId());
        c.setFornecedorNome(novo.getNome());
        repo.atualizar(c);
    }

    public Compra buscarPorId(int id) { return repo.buscarPorId(id); }

    public List<Compra> listar() {
        List<Compra> l = repo.listar();
        l.sort((a, b) -> b.getData().compareTo(a.getData()));
        return l;
    }
}
