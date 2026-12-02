package cachacaria.util;

import cachacaria.Sistema;
import cachacaria.model.Acessorio;
import cachacaria.model.Cachaca;
import cachacaria.model.Cliente;
import cachacaria.model.Fornecedor;
import cachacaria.model.FormaPagamento;
import cachacaria.model.Item;
import cachacaria.model.Licor;
import cachacaria.model.Produto;
import cachacaria.model.TipoCachaca;
import cachacaria.service.RegraNegocioException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public final class DadosExemplo {
    private DadosExemplo() { }

    public static void carregar(Sistema s) throws RegraNegocioException {
        Fornecedor alambique = fornecedor("Alambique Família (produção própria)", "11.222.333/0001-81", "");
        s.fornecedores().inserir(alambique);
        s.fornecedores().inserir(fornecedor("Vidraria e Embalagens Ltda", "11.444.777/0001-61", "(81) 3333-0000"));

        Produto prata = cachaca("Cachaça Pura Sabor do Una 965 ml", 965, 38, TipoCachaca.PRATA, "", 0, "L001", 28, 49.9, 40, 10);
        prata.setImagem("pura.jpg");
        Produto ouro = cachaca("Cachaça Umburana Sabor do Una", 965, 38, TipoCachaca.OURO, "Umburana", 0, "L002", 33, 59.9, 25, 8);
        ouro.setImagem("umburana.jpg");
        Produto carvalho = licor("Cachaça Frutas Tropicais Sabor do Una", "Frutas tropicais", 965, 38, 30, 54.9, 15, 5);
        carvalho.setImagem("frutas.jpg");
        Produto balsamo = cachaca("Cachaça Premium Bálsamo", 750, 44, TipoCachaca.PREMIUM, "Bálsamo", 6, "L004", 70, 150, 8, 3);
        Produto jenipapo = licor("Licor de Jenipapo", "Jenipapo", 500, 20, 15, 32, 20, 6);
        Produto cafe = licor("Licor de Café com Cachaça", "Café", 500, 18, 16, 34, 12, 6);
        Produto copo = acessorio("Copo dose de vidro", "Copo", "Vidro", 3, 8, 50, 15);
        Produto kit = acessorio("Kit presente (caixa de madeira)", "Kit", "Madeira", 22, 49.9, 10, 5);
        Produto[] todos = {prata, ouro, carvalho, balsamo, jenipapo, cafe, copo, kit};
        for (Produto p : todos) s.produtos().inserir(p);

        Cliente joao = cliente("João da Silva", "529.982.247-25", "(81) 99999-1111", "joao@exemplo.com", LocalDate.of(1985, 3, 12));
        Cliente maria = cliente("Maria Souza", "111.444.777-35", "(81) 98888-2222", "maria@exemplo.com", LocalDate.of(1992, 7, 21));
        Cliente menor = cliente("Pedro Menor de Idade", "123.456.789-09", "", "", LocalDate.now().minusYears(16));
        s.clientes().inserir(joao);
        s.clientes().inserir(maria);
        s.clientes().inserir(menor);

        List<Item> compra = new ArrayList<>();
        compra.add(Item.deCompra(prata, 20, 17.5));
        compra.add(Item.deCompra(copo, 30, 2.8));
        s.compras().registrar(alambique, compra);

        s.vendas().registrar(joao, FormaPagamento.PIX, itens(Item.deVenda(prata, 6), Item.deVenda(copo, 2)));
        s.vendas().registrar(maria, FormaPagamento.CREDITO, itens(Item.deVenda(carvalho, 2), Item.deVenda(kit, 1)));
        s.vendas().registrar(joao, FormaPagamento.DINHEIRO, itens(Item.deVenda(jenipapo, 3)));
    }

    private static List<Item> itens(Item... itens) {
        List<Item> l = new ArrayList<>();
        for (Item i : itens) l.add(i);
        return l;
    }

    private static Fornecedor fornecedor(String nome, String cnpj, String telefone) {
        Fornecedor f = new Fornecedor();
        f.setNome(nome);
        f.setCnpj(cnpj);
        f.setTelefone(telefone);
        f.setEmail("");
        f.setCidade("");
        return f;
    }

    private static Cliente cliente(String nome, String cpf, String tel, String email, LocalDate nasc) {
        Cliente c = new Cliente();
        c.setNome(nome);
        c.setCpf(cpf);
        c.setTelefone(tel);
        c.setEmail(email);
        c.setDataNascimento(nasc);
        return c;
    }

    private static Produto cachaca(String nome, int ml, double teor, TipoCachaca tipo, String madeira, int anos,
                                   String lote, double custo, double venda, int estoque, int minimo) {
        Cachaca c = new Cachaca();
        c.setNome(nome);
        c.setVolumeMl(ml);
        c.setTeorAlcoolico(teor);
        c.setTipo(tipo);
        c.setMadeira(madeira);
        c.setAnosEnvelhecimento(anos);
        c.setAlambique("Sabor do Una");
        c.setLote(lote);
        base(c, custo, venda, estoque, minimo);
        return c;
    }

    private static Produto licor(String nome, String sabor, int ml, double teor, double custo, double venda,
                                 int estoque, int minimo) {
        Licor l = new Licor();
        l.setNome(nome);
        l.setSabor(sabor);
        l.setVolumeMl(ml);
        l.setTeorAlcoolico(teor);
        base(l, custo, venda, estoque, minimo);
        return l;
    }

    private static Produto acessorio(String nome, String tipo, String material, double custo, double venda,
                                     int estoque, int minimo) {
        Acessorio a = new Acessorio();
        a.setNome(nome);
        a.setTipoAcessorio(tipo);
        a.setMaterial(material);
        base(a, custo, venda, estoque, minimo);
        return a;
    }

    private static void base(Produto p, double custo, double venda, int estoque, int minimo) {
        p.setPrecoCusto(custo);
        p.setPrecoVenda(venda);
        p.setEstoque(estoque);
        p.setEstoqueMinimo(minimo);
    }
}
