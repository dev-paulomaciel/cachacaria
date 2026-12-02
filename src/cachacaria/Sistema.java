package cachacaria;

import cachacaria.dao.Repositorio;
import cachacaria.model.Cliente;
import cachacaria.model.Compra;
import cachacaria.model.Fornecedor;
import cachacaria.model.Produto;
import cachacaria.model.Venda;
import cachacaria.service.ClienteService;
import cachacaria.service.CompraService;
import cachacaria.service.FaturaService;
import cachacaria.service.FornecedorService;
import cachacaria.service.ProdutoService;
import cachacaria.service.RelatorioService;
import cachacaria.service.VendaService;

public class Sistema {
    private final ProdutoService produtos;
    private final ClienteService clientes;
    private final FornecedorService fornecedores;
    private final VendaService vendas;
    private final CompraService compras;
    private final RelatorioService relatorios;
    private final FaturaService faturas;

    public Sistema() {
        produtos = new ProdutoService(new Repositorio<Produto>("produtos.dat"));
        clientes = new ClienteService(new Repositorio<Cliente>("clientes.dat"));
        fornecedores = new FornecedorService(new Repositorio<Fornecedor>("fornecedores.dat"));
        vendas = new VendaService(new Repositorio<Venda>("vendas.dat"), produtos);
        compras = new CompraService(new Repositorio<Compra>("compras.dat"), produtos);
        relatorios = new RelatorioService(vendas, compras, produtos);
        faturas = new FaturaService();
    }

    public ProdutoService produtos() { return produtos; }
    public ClienteService clientes() { return clientes; }
    public FornecedorService fornecedores() { return fornecedores; }
    public VendaService vendas() { return vendas; }
    public CompraService compras() { return compras; }
    public RelatorioService relatorios() { return relatorios; }
    public FaturaService faturas() { return faturas; }
}
