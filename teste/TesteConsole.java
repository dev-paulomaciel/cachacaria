import cachacaria.Sistema;
import cachacaria.model.*;
import cachacaria.service.*;
import cachacaria.util.DadosExemplo;
import cachacaria.util.Formato;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

public class TesteConsole {
    private static int ok = 0, falhas = 0;

    private static void verifica(boolean condicao, String descricao) {
        if (condicao) { ok++; System.out.println("  [OK]   " + descricao); }
        else { falhas++; System.out.println("  [FALHA] " + descricao); }
    }

    private static List<Item> lista(Item... itens) {
        List<Item> l = new ArrayList<>();
        for (Item i : itens) l.add(i);
        return l;
    }

    public static void main(String[] args) throws Exception {
        Sistema s = new Sistema();
        System.out.println("== Dados de exemplo ==");
        DadosExemplo.carregar(s);
        verifica(s.produtos().listar().size() == 8, "8 produtos cadastrados");
        verifica(s.clientes().listar().size() == 3, "3 clientes cadastrados");
        verifica(s.vendas().listar().size() == 3, "3 vendas registradas");

        System.out.println("== Regras de negócio ==");
        Cliente menor = null, joao = null;
        for (Cliente c : s.clientes().listar()) {
            if (c.getNome().startsWith("Pedro")) menor = c;
            if (c.getNome().startsWith("João")) joao = c;
        }
        Produto prata = null, copo = null, ouro = null, balsamo = null;
        for (Produto p : s.produtos().listar()) {
            if (p.getNome().contains("Pura")) prata = p;
            if (p.getNome().contains("Copo")) copo = p;
            if (p.getNome().contains("Umburana")) ouro = p;
            if (p.getNome().contains("Bálsamo")) balsamo = p;
        }
        try {
            s.vendas().registrar(menor, FormaPagamento.PIX, lista(Item.deVenda(prata, 1)));
            verifica(false, "menor de idade não pode comprar cachaça");
        } catch (RegraNegocioException e) { verifica(true, "menor de idade bloqueado: " + e.getMessage()); }

        int estoqueCopoAntes = s.produtos().buscarPorId(copo.getId()).getEstoque();
        try {
            s.vendas().registrar(menor, FormaPagamento.PIX, lista(Item.deVenda(copo, 1)));
            verifica(s.produtos().buscarPorId(copo.getId()).getEstoque() == estoqueCopoAntes - 1,
                    "menor pode comprar acessório (não alcoólico)");
        } catch (RegraNegocioException e) { verifica(false, "menor deveria poder comprar copo: " + e.getMessage()); }

        try {
            s.vendas().registrar(joao, FormaPagamento.PIX, lista(Item.deVenda(prata, 9999)));
            verifica(false, "estoque insuficiente");
        } catch (RegraNegocioException e) { verifica(true, "estoque insuficiente bloqueado: " + e.getMessage()); }

        try {
            s.vendas().registrar(joao, FormaPagamento.PIX, lista());
            verifica(false, "venda sem itens");
        } catch (RegraNegocioException e) { verifica(true, "venda sem itens bloqueada"); }

        ResultadoVenda r = s.vendas().registrar(joao, FormaPagamento.DEBITO, lista(Item.deVenda(balsamo, 6)));
        verifica(r.getAlertas().size() == 1, "alerta de estoque mínimo emitido: " + r.getAlertas());

        int antes = s.produtos().buscarPorId(balsamo.getId()).getEstoque();
        s.vendas().cancelar(r.getVenda().getId());
        verifica(s.produtos().buscarPorId(balsamo.getId()).getEstoque() == antes + 6, "cancelar venda devolve estoque");

        Cliente ruim = new Cliente();
        ruim.setNome("Teste"); ruim.setCpf("123.456"); ruim.setDataNascimento(java.time.LocalDate.of(1990, 1, 1));
        try { s.clientes().inserir(ruim); verifica(false, "CPF inválido"); }
        catch (RegraNegocioException e) { verifica(true, "CPF incompleto recusado"); }
        Cliente livre = new Cliente();
        livre.setNome("CPF livre"); livre.setCpf("133.459.877-16"); livre.setDataNascimento(java.time.LocalDate.of(1990, 1, 1));
        s.clientes().inserir(livre);
        verifica(livre.getCpf().equals("133.459.877-16"), "qualquer CPF com 11 dígitos é aceito (validação de dígitos desligada em Config)");
        Cliente dup = new Cliente();
        dup.setNome("Duplicado"); dup.setCpf("52998224725"); dup.setDataNascimento(java.time.LocalDate.of(1990, 1, 1));
        try { s.clientes().inserir(dup); verifica(false, "CPF duplicado"); }
        catch (RegraNegocioException e) { verifica(true, "CPF duplicado recusado"); }
        Cachaca leve = new Cachaca();
        leve.setNome("Cachaça leve"); leve.setVolumeMl(700); leve.setTeorAlcoolico(20); leve.setPrecoVenda(10);
        s.produtos().inserir(leve);
        verifica(leve.getId() > 0, "teor alcoólico da cachaça não tem faixa mínima/máxima específica");
        Cachaca absurda = new Cachaca();
        absurda.setNome("Absurda"); absurda.setVolumeMl(700); absurda.setTeorAlcoolico(150); absurda.setPrecoVenda(10);
        try { s.produtos().inserir(absurda); verifica(false, "teor acima de 100%"); }
        catch (RegraNegocioException e) { verifica(true, "teor acima de 100% recusado: " + e.getMessage()); }

        System.out.println("== Compras ==");
        Fornecedor forn = s.fornecedores().listar().get(0);
        int estOuro = s.produtos().buscarPorId(ouro.getId()).getEstoque();
        Compra c = s.compras().registrar(forn, lista(Item.deCompra(ouro, 10, 30)));
        verifica(s.produtos().buscarPorId(ouro.getId()).getEstoque() == estOuro + 10, "compra soma ao estoque");
        s.compras().cancelar(c.getId());
        verifica(s.produtos().buscarPorId(ouro.getId()).getEstoque() == estOuro, "cancelar compra retira do estoque");

        System.out.println("== Fatura ==");
        Venda v = s.vendas().listar().get(0);
        String texto = s.faturas().gerarTexto(v);
        System.out.println(texto);
        verifica(s.faturas().salvar(v).exists(), "arquivo de fatura gravado");

        System.out.println("== Relatórios (todo o período) ==");
        RelatorioService rel = s.relatorios();
        YearMonth mes = YearMonth.now();
        System.out.println("  Total de vendas do mês: " + Formato.moeda(rel.totalVendas(mes)));
        System.out.println("  Mais vendido: " + rel.rankingProdutos(null).get(0).getNome());
        List<Ranking> rp = rel.rankingProdutos(null);
        System.out.println("  Menos vendido: " + rp.get(rp.size() - 1).getNome());
        System.out.println("  Melhor cliente: " + rel.rankingClientes(null).get(0).getNome());
        System.out.println("  Dia com mais vendas: " + rel.rankingDias(null).get(0).getNome());
        System.out.println("  Lucro bruto: " + Formato.moeda(rel.lucroBruto(null)));
        verifica(rel.quantidadeVendas(mes) == s.vendas().listar().size(), "vendas do mês batem com o total");

        System.out.println("== Persistência (reabre os arquivos) ==");
        Sistema s2 = new Sistema();
        verifica(s2.produtos().listar().size() == s.produtos().listar().size(), "produtos recarregados do arquivo");
        verifica(s2.vendas().listar().size() == s.vendas().listar().size(), "vendas recarregadas do arquivo");
        verifica(s2.clientes().listar().size() == s.clientes().listar().size(), "clientes recarregados do arquivo");

        System.out.println();
        System.out.println(falhas == 0 ? "TUDO OK (" + ok + " verificações)" : "FALHAS: " + falhas);
        System.exit(falhas == 0 ? 0 : 1);
    }
}
