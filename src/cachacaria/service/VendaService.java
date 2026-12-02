package cachacaria.service;

import cachacaria.dao.Repositorio;
import cachacaria.model.Cliente;
import cachacaria.model.FormaPagamento;
import cachacaria.model.Item;
import cachacaria.model.Produto;
import cachacaria.model.Venda;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VendaService {
    private final Repositorio<Venda> repo;
    private final ProdutoService produtos;

    public VendaService(Repositorio<Venda> repo, ProdutoService produtos) {
        this.repo = repo;
        this.produtos = produtos;
    }

    public ResultadoVenda registrar(Cliente cliente, FormaPagamento forma, List<Item> itens)
            throws RegraNegocioException {
        return registrar(cliente, forma, itens, LocalDate.now());
    }

    public ResultadoVenda registrar(Cliente cliente, FormaPagamento forma, List<Item> itens, LocalDate data)
            throws RegraNegocioException {
        if (data == null) data = LocalDate.now();
        if (data.isAfter(LocalDate.now())) throw new RegraNegocioException("A data da venda não pode estar no futuro.");
        if (cliente == null) throw new RegraNegocioException("Selecione um cliente.");
        if (forma == null) throw new RegraNegocioException("Selecione a forma de pagamento.");
        if (itens == null || itens.isEmpty()) throw new RegraNegocioException("Adicione pelo menos um item à venda.");

        Map<Integer, Integer> pedido = new LinkedHashMap<>();
        for (Item i : itens) pedido.merge(i.getProdutoId(), i.getQuantidade(), Integer::sum);

        Map<Integer, Produto> envolvidos = new LinkedHashMap<>();
        boolean temAlcool = false;
        for (Map.Entry<Integer, Integer> e : pedido.entrySet()) {
            Produto p = produtos.buscarPorId(e.getKey());
            if (p == null) throw new RegraNegocioException("Produto não encontrado (código " + e.getKey() + ").");
            if (e.getValue() <= 0) throw new RegraNegocioException("A quantidade de \"" + p.getNome() + "\" deve ser maior que zero.");
            if (p.getEstoque() < e.getValue())
                throw new RegraNegocioException("Estoque insuficiente de \"" + p.getNome() + "\": disponível "
                        + p.getEstoque() + ", solicitado " + e.getValue() + ".");
            if (p.isAlcoolico()) temAlcool = true;
            envolvidos.put(p.getId(), p);
        }
        if (temAlcool && !cliente.isMaiorDeIdade())
            throw new RegraNegocioException("Venda de bebida alcoólica proibida para menores de 18 anos.");

        List<String> alertas = new ArrayList<>();
        for (Produto p : envolvidos.values()) {
            p.setEstoque(p.getEstoque() - pedido.get(p.getId()));
            produtos.persistir(p);
            if (p.isEstoqueBaixo())
                alertas.add("ALERTA: o estoque de \"" + p.getNome() + "\" está em " + p.getEstoque()
                        + " un., abaixo do mínimo de " + p.getEstoqueMinimo() + ". Faça uma compra!");
        }

        Venda v = new Venda();
        v.setData(data.atTime(LocalTime.now()));
        v.setClienteId(cliente.getId());
        v.setClienteNome(cliente.getNome());
        v.setClienteCpf(cliente.getCpf());
        v.setFormaPagamento(forma);
        v.setItens(new ArrayList<>(itens));
        repo.inserir(v);
        return new ResultadoVenda(v, alertas);
    }

    public void cancelar(int id) throws RegraNegocioException {
        Venda v = repo.buscarPorId(id);
        if (v == null) throw new RegraNegocioException("Venda não encontrada.");
        for (Item i : v.getItens()) {
            Produto p = produtos.buscarPorId(i.getProdutoId());
            if (p != null) {
                p.setEstoque(p.getEstoque() + i.getQuantidade());
                produtos.persistir(p);
            }
        }
        repo.remover(id);
    }

    public void alterarFormaPagamento(int id, FormaPagamento nova) throws RegraNegocioException {
        Venda v = repo.buscarPorId(id);
        if (v == null) throw new RegraNegocioException("Venda não encontrada.");
        if (nova == null) throw new RegraNegocioException("Selecione a forma de pagamento.");
        v.setFormaPagamento(nova);
        repo.atualizar(v);
    }

    public Venda buscarPorId(int id) { return repo.buscarPorId(id); }

    public List<Venda> listar() {
        List<Venda> l = repo.listar();
        l.sort((a, b) -> b.getData().compareTo(a.getData()));
        return l;
    }
}
