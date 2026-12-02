package cachacaria.service;

import cachacaria.model.Item;
import cachacaria.model.Venda;
import cachacaria.util.Config;
import cachacaria.util.Formato;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;

public class FaturaService {
    private static final int LARGURA = 64;

    public String gerarTexto(Venda v) {
        StringBuilder sb = new StringBuilder();
        String dupla = repetir('=', LARGURA);
        String simples = repetir('-', LARGURA);
        sb.append(dupla).append('\n');
        sb.append(centralizar(Config.NOME_LOJA.toUpperCase())).append('\n');
        sb.append(centralizar(Config.MARCA)).append('\n');
        sb.append(centralizar("CNPJ: " + Config.CNPJ_LOJA)).append('\n');
        sb.append(dupla).append('\n');
        sb.append(String.format("FATURA Nº %06d", v.getId()));
        String data = "Data: " + Formato.dataHora(v.getData());
        sb.append(repetir(' ', Math.max(1, LARGURA - 14 - data.length()))).append(data).append('\n');
        sb.append("Cliente: ").append(v.getClienteNome()).append('\n');
        sb.append("CPF: ").append(v.getClienteCpf()).append('\n');
        sb.append("Pagamento: ").append(v.getFormaPagamento()).append('\n');
        sb.append(simples).append('\n');
        sb.append(String.format("%-4s %-28s %4s %12s %12s%n", "ITEM", "PRODUTO", "QTD", "UNITÁRIO", "SUBTOTAL"));
        sb.append(simples).append('\n');
        int n = 1;
        for (Item i : v.getItens()) {
            sb.append(String.format("%-4d %-28.28s %4d %12s %12s%n", n++, i.getProdutoNome(), i.getQuantidade(),
                    Formato.moeda(i.getPrecoUnitario()), Formato.moeda(i.getSubtotal())));
        }
        sb.append(simples).append('\n');
        sb.append(String.format("%-" + (LARGURA - 12) + "s %12s%n", "TOTAL (" + v.getQuantidadeItens() + " itens)",
                Formato.moeda(v.getTotal())));
        sb.append(dupla).append('\n');
        sb.append(centralizar("Venda de bebida alcoólica proibida para menores de 18 anos.")).append('\n');
        sb.append(centralizar("Beba com moderação. Obrigado pela preferência!")).append('\n');
        return sb.toString();
    }

    public File salvar(Venda v) throws IOException {
        File pasta = new File(Config.PASTA_FATURAS);
        if (!pasta.exists()) pasta.mkdirs();
        File arquivo = new File(pasta, String.format("fatura_%06d.txt", v.getId()));
        try (BufferedWriter w = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(arquivo), StandardCharsets.UTF_8))) {
            w.write(gerarTexto(v));
        }
        return arquivo;
    }

    private static String centralizar(String t) {
        int espacos = Math.max(0, (LARGURA - t.length()) / 2);
        return repetir(' ', espacos) + t;
    }

    private static String repetir(char c, int vezes) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < vezes; i++) sb.append(c);
        return sb.toString();
    }
}
