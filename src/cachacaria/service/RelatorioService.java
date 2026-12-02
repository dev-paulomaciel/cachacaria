package cachacaria.service;

import cachacaria.model.Compra;
import cachacaria.model.Item;
import cachacaria.model.Produto;
import cachacaria.model.Venda;
import cachacaria.util.Formato;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class RelatorioService {
    private final VendaService vendas;
    private final CompraService compras;
    private final ProdutoService produtos;

    public RelatorioService(VendaService vendas, CompraService compras, ProdutoService produtos) {
        this.vendas = vendas;
        this.compras = compras;
        this.produtos = produtos;
    }

    private static boolean noPeriodo(LocalDateTime data, YearMonth mes) {
        return mes == null || YearMonth.from(data).equals(mes);
    }

    private List<Venda> vendasDoPeriodo(YearMonth mes) {
        List<Venda> r = new ArrayList<>();
        for (Venda v : vendas.listar()) if (noPeriodo(v.getData(), mes)) r.add(v);
        return r;
    }

    public int quantidadeVendas(YearMonth mes) { return vendasDoPeriodo(mes).size(); }

    public double totalVendas(YearMonth mes) {
        double t = 0;
        for (Venda v : vendasDoPeriodo(mes)) t += v.getTotal();
        return t;
    }

    public double totalCompras(YearMonth mes) {
        double t = 0;
        for (Compra c : compras.listar()) if (noPeriodo(c.getData(), mes)) t += c.getTotal();
        return t;
    }

    public double ticketMedio(YearMonth mes) {
        int q = quantidadeVendas(mes);
        return q == 0 ? 0 : totalVendas(mes) / q;
    }

    public double lucroBruto(YearMonth mes) {
        double lucro = 0;
        for (Venda v : vendasDoPeriodo(mes))
            for (Item i : v.getItens()) lucro += (i.getPrecoUnitario() - i.getCustoUnitario()) * i.getQuantidade();
        return lucro;
    }

    public List<Ranking> rankingProdutos(YearMonth mes) {
        Map<Integer, Ranking> mapa = new LinkedHashMap<>();
        for (Produto p : produtos.listar()) mapa.put(p.getId(), new Ranking(p.getNome()));
        for (Venda v : vendasDoPeriodo(mes)) {
            for (Item i : v.getItens()) {
                Ranking r = mapa.get(i.getProdutoId());
                if (r == null) {
                    r = new Ranking(i.getProdutoNome() + " (removido)");
                    mapa.put(i.getProdutoId(), r);
                }
                r.somar(i.getQuantidade(), i.getSubtotal());
            }
        }
        List<Ranking> lista = new ArrayList<>(mapa.values());
        lista.sort((a, b) -> {
            int c = Integer.compare(b.getQuantidade(), a.getQuantidade());
            return c != 0 ? c : Double.compare(b.getValor(), a.getValor());
        });
        return lista;
    }

    public List<Ranking> rankingClientes(YearMonth mes) {
        Map<Integer, Ranking> mapa = new LinkedHashMap<>();
        for (Venda v : vendasDoPeriodo(mes)) {
            Ranking r = mapa.get(v.getClienteId());
            if (r == null) {
                r = new Ranking(v.getClienteNome());
                mapa.put(v.getClienteId(), r);
            }
            r.somar(1, v.getTotal());
        }
        List<Ranking> lista = new ArrayList<>(mapa.values());
        lista.sort((a, b) -> Double.compare(b.getValor(), a.getValor()));
        return lista;
    }

    public List<Ranking> rankingDias(YearMonth mes) {
        Map<LocalDate, Ranking> mapa = new LinkedHashMap<>();
        for (Venda v : vendasDoPeriodo(mes)) {
            LocalDate dia = v.getData().toLocalDate();
            Ranking r = mapa.get(dia);
            if (r == null) {
                r = new Ranking(Formato.data(dia));
                mapa.put(dia, r);
            }
            r.somar(1, v.getTotal());
        }
        List<Ranking> lista = new ArrayList<>(mapa.values());
        lista.sort((a, b) -> Double.compare(b.getValor(), a.getValor()));
        return lista;
    }

    public List<Produto> produtosEstoqueBaixo() { return produtos.listarEstoqueBaixo(); }
}
