package cachacaria.web;

import cachacaria.Sistema;
import cachacaria.model.*;
import cachacaria.service.*;
import cachacaria.util.Formato;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

public class Servidor {
    private final Sistema s;

    public Servidor(Sistema s) { this.s = s; }

    public void iniciar(int porta) throws IOException {
        HttpServer h = HttpServer.create(new InetSocketAddress("localhost", porta), 0);
        h.createContext("/api/produtos", ex -> json(ex, 200, produtos()));
        h.createContext("/api/clientes", ex -> json(ex, 200, clientes()));
        h.createContext("/api/resumo", ex -> json(ex, 200, resumo(mesDe(ex))));
        h.createContext("/api/venda", this::venda);
        h.createContext("/api/novo-produto", this::novoProduto);
        h.createContext("/api/novo-cliente", this::novoCliente);
        h.createContext("/api/excluir-produto", ex -> excluir(ex, true));
        h.createContext("/api/excluir-cliente", ex -> excluir(ex, false));
        h.createContext("/", this::estatico);
        h.start();
    }

    private String produtos() {
        StringBuilder b = new StringBuilder("[");
        for (Produto p : s.produtos().listar()) {
            if (b.length() > 1) b.append(',');
            b.append("{\"id\":").append(p.getId()).append(",\"nome\":").append(q(p.getNome()))
             .append(",\"categoria\":").append(q(p.getCategoria())).append(",\"detalhes\":").append(q(p.getDetalhes()))
             .append(",\"preco\":").append(p.getPrecoVenda()).append(",\"estoque\":").append(p.getEstoque())
             .append(",\"minimo\":").append(p.getEstoqueMinimo()).append(",\"baixo\":").append(p.isEstoqueBaixo())
             .append(",\"imagem\":").append(p.getImagem() == null ? "null" : q("img/" + p.getImagem()));
            camposEdicao(b, p);
            b.append('}');
        }
        return b.append(']').toString();
    }

    private String clientes() {
        StringBuilder b = new StringBuilder("[");
        for (Cliente c : s.clientes().listar()) {
            if (b.length() > 1) b.append(',');
            b.append("{\"id\":").append(c.getId()).append(",\"nome\":").append(q(c.getNome()))
             .append(",\"cpf\":").append(q(c.getCpf())).append(",\"telefone\":").append(q(c.getTelefone()))
             .append(",\"email\":").append(q(c.getEmail())).append(",\"nascimento\":").append(q(String.valueOf(c.getDataNascimento())))
             .append(",\"maior\":").append(c.isMaiorDeIdade()).append('}');
        }
        return b.append(']').toString();
    }

    private String resumo(YearMonth mes) {
        RelatorioService r = s.relatorios();
        List<Ranking> prod = r.rankingProdutos(mes), cli = r.rankingClientes(mes), dias = r.rankingDias(mes);
        boolean vendeu = r.quantidadeVendas(mes) > 0;
        StringBuilder baixos = new StringBuilder("[");
        for (Produto p : r.produtosEstoqueBaixo()) {
            if (baixos.length() > 1) baixos.append(',');
            baixos.append(q(p.getNome() + " — " + p.getEstoque() + " un. (mín. " + p.getEstoqueMinimo() + ")"));
        }
        String dia = "-";
        if (vendeu) {
            Ranking d = dias.get(0);
            dia = d.getNome() + " — " + d.getQuantidade() + (d.getQuantidade() == 1 ? " venda, " : " vendas, ") + Formato.moeda(d.getValor());
        }
        return "{\"mes\":" + q(mes.toString()) + ",\"vendas\":" + r.quantidadeVendas(mes) + ",\"total\":" + r.totalVendas(mes)
                + ",\"lucro\":" + r.lucroBruto(mes) + ",\"diaMaisVendas\":" + q(dia)
                + ",\"maisVendido\":" + q(vendeu ? prod.get(0).getNome() : "-")
                + ",\"menosVendido\":" + q(vendeu ? prod.get(prod.size() - 1).getNome() : "-")
                + ",\"melhorCliente\":" + q(vendeu ? cli.get(0).getNome() : "-") + ",\"alertas\":" + baixos.append(']') + "}";
    }

    private static YearMonth mesDe(HttpExchange ex) {
        String qs = ex.getRequestURI().getQuery();
        try {
            if (qs != null && qs.startsWith("mes=")) return YearMonth.parse(qs.substring(4));
        } catch (RuntimeException e) {  }
        return YearMonth.now();
    }

    private static void camposEdicao(StringBuilder b, Produto p) {
        b.append(",\"tipo\":").append(q(p instanceof Cachaca ? "cachaca" : p instanceof Licor ? "licor" : "acessorio"))
         .append(",\"custo\":").append(p.getPrecoCusto());
        if (p instanceof Bebida) {
            Bebida x = (Bebida) p;
            b.append(",\"volume\":").append(x.getVolumeMl()).append(",\"teor\":").append(x.getTeorAlcoolico());
        }
        if (p instanceof Cachaca) {
            Cachaca c = (Cachaca) p;
            b.append(",\"classificacao\":").append(q(c.getTipo().name())).append(",\"madeira\":").append(q(c.getMadeira()))
             .append(",\"anos\":").append(c.getAnosEnvelhecimento()).append(",\"lote\":").append(q(c.getLote()));
        }
        if (p instanceof Licor) b.append(",\"sabor\":").append(q(((Licor) p).getSabor()));
        if (p instanceof Acessorio) {
            Acessorio a = (Acessorio) p;
            b.append(",\"tipoAcessorio\":").append(q(a.getTipoAcessorio())).append(",\"material\":").append(q(a.getMaterial()));
        }
    }

    private void venda(HttpExchange ex) throws IOException {
        try {
            Map<String, String> f = form(ex);
            Cliente c = s.clientes().buscarPorId(Integer.parseInt(f.getOrDefault("cliente", "0")));
            List<Item> itens = new ArrayList<>();
            for (String it : f.getOrDefault("itens", "").split(",")) {
                String[] pq = it.split(":");
                Produto p = pq.length == 2 ? s.produtos().buscarPorId(Integer.parseInt(pq[0])) : null;
                if (p != null) itens.add(Item.deVenda(p, Integer.parseInt(pq[1])));
            }
            String d = tx(f, "data");
            LocalDate data = d.isEmpty() ? LocalDate.now() : LocalDate.parse(d);
            ResultadoVenda r = s.vendas().registrar(c, FormaPagamento.valueOf(f.getOrDefault("forma", "PIX")), itens, data);
            s.faturas().salvar(r.getVenda());
            StringBuilder a = new StringBuilder("[");
            for (String t : r.getAlertas()) { if (a.length() > 1) a.append(','); a.append(q(t)); }
            json(ex, 200, "{\"id\":" + r.getVenda().getId() + ",\"total\":" + r.getVenda().getTotal()
                    + ",\"fatura\":" + q(s.faturas().gerarTexto(r.getVenda())) + ",\"alertas\":" + a.append(']') + "}");
        } catch (RegraNegocioException e) {
            json(ex, 400, "{\"erro\":" + q(e.getMessage()) + "}");
        } catch (DateTimeException e) {
            json(ex, 400, "{\"erro\":\"Informe uma data válida para a venda.\"}");
        } catch (RuntimeException e) {
            json(ex, 400, "{\"erro\":\"Dados da venda inválidos.\"}");
        }
    }

    private void novoProduto(HttpExchange ex) throws IOException {
        if (!ex.getRequestMethod().equals("POST")) { json(ex, 405, "{\"erro\":\"use POST\"}"); return; }
        try {
            Map<String, String> f = form(ex);
            String sid = tx(f, "id");
            Produto atual = sid.isEmpty() ? null : s.produtos().buscarPorId(Integer.parseInt(sid));
            if (!sid.isEmpty() && atual == null) throw new RegraNegocioException("Produto não encontrado.");
            String t = atual == null ? f.getOrDefault("tipo", "cachaca")
                    : atual instanceof Cachaca ? "cachaca" : atual instanceof Licor ? "licor" : "acessorio";
            byte[] foto = lerFoto(tx(f, "imagem"));
            Produto p;
            if (t.equals("acessorio")) {
                Acessorio a = new Acessorio();
                a.setTipoAcessorio(tx(f, "tipoAcessorio"));
                a.setMaterial(tx(f, "material"));
                p = a;
            } else {
                Bebida b;
                if (t.equals("licor")) {
                    Licor l = new Licor();
                    l.setSabor(tx(f, "sabor"));
                    b = l;
                } else {
                    Cachaca c = new Cachaca();
                    c.setTipo(TipoCachaca.valueOf(f.getOrDefault("classificacao", "PRATA")));
                    c.setMadeira(tx(f, "madeira"));
                    c.setAnosEnvelhecimento(inteiro(f, "anos"));
                    c.setLote(tx(f, "lote"));
                    c.setAlambique("Sabor do Una");
                    b = c;
                }
                b.setVolumeMl(inteiro(f, "volume"));
                b.setTeorAlcoolico(Formato.parseNumero(tx(f, "teor")));
                p = b;
            }
            p.setNome(tx(f, "nome"));
            p.setPrecoCusto(Formato.parseNumero(tx(f, "custo")));
            p.setPrecoVenda(Formato.parseNumero(tx(f, "preco")));
            p.setEstoque(inteiro(f, "estoque"));
            p.setEstoqueMinimo(inteiro(f, "minimo"));
            if (atual == null) {
                s.produtos().inserir(p);
            } else {
                p.setId(atual.getId());
                p.setImagem(atual.getImagem());
                s.produtos().modificar(p);
            }
            if (foto != null) gravarFoto(p, foto);
            json(ex, 200, "{\"id\":" + p.getId() + "}");
        } catch (RegraNegocioException e) {
            json(ex, 400, "{\"erro\":" + q(e.getMessage()) + "}");
        } catch (RuntimeException e) {
            json(ex, 400, "{\"erro\":\"Confira os campos numéricos (preços, estoque, volume e teor): use só dígitos, vírgula ou ponto.\"}");
        }
    }

    private void novoCliente(HttpExchange ex) throws IOException {
        if (!ex.getRequestMethod().equals("POST")) { json(ex, 405, "{\"erro\":\"use POST\"}"); return; }
        try {
            Map<String, String> f = form(ex);
            String sid = tx(f, "id");
            Cliente c = new Cliente();
            c.setNome(tx(f, "nome"));
            c.setCpf(tx(f, "cpf"));
            c.setTelefone(tx(f, "telefone"));
            c.setEmail(tx(f, "email"));
            c.setDataNascimento(LocalDate.parse(tx(f, "nascimento")));
            if (sid.isEmpty()) {
                s.clientes().inserir(c);
            } else {
                c.setId(Integer.parseInt(sid));
                s.clientes().modificar(c);
            }
            json(ex, 200, "{\"id\":" + c.getId() + ",\"nome\":" + q(c.getNome()) + "}");
        } catch (RegraNegocioException e) {
            json(ex, 400, "{\"erro\":" + q(e.getMessage()) + "}");
        } catch (DateTimeException e) {
            json(ex, 400, "{\"erro\":\"Informe uma data de nascimento válida.\"}");
        } catch (RuntimeException e) {
            json(ex, 400, "{\"erro\":\"Dados do cliente inválidos.\"}");
        }
    }

    private void excluir(HttpExchange ex, boolean produto) throws IOException {
        if (!ex.getRequestMethod().equals("POST")) { json(ex, 405, "{\"erro\":\"use POST\"}"); return; }
        try {
            int id = Integer.parseInt(tx(form(ex), "id"));
            if (produto) {
                Produto p = s.produtos().buscarPorId(id);
                s.produtos().apagar(id);
                if (p != null && p.getImagem() != null && p.getImagem().startsWith("produto_"))
                    new File("web/img", p.getImagem()).delete();
            } else {
                s.clientes().apagar(id);
            }
            json(ex, 200, "{\"ok\":true}");
        } catch (RegraNegocioException e) {
            json(ex, 400, "{\"erro\":" + q(e.getMessage()) + "}");
        } catch (RuntimeException e) {
            json(ex, 400, "{\"erro\":\"Registro inválido.\"}");
        }
    }

    private static byte[] lerFoto(String dados) throws RegraNegocioException {
        if (dados.isEmpty()) return null;
        byte[] b;
        try {
            b = Base64.getDecoder().decode(dados.substring(dados.indexOf(',') + 1));
        } catch (IllegalArgumentException e) {
            throw new RegraNegocioException("Imagem inválida.");
        }
        boolean jpg = b.length > 3 && b[0] == (byte) 0xFF && b[1] == (byte) 0xD8 && b[2] == (byte) 0xFF;
        boolean png = b.length > 4 && b[0] == (byte) 0x89 && b[1] == 0x50 && b[2] == 0x4E && b[3] == 0x47;
        if (!jpg && !png) throw new RegraNegocioException("A imagem precisa ser JPG ou PNG.");
        if (b.length > 4000000) throw new RegraNegocioException("A imagem é muito grande (máximo 4 MB).");
        return b;
    }

    private void gravarFoto(Produto p, byte[] bytes) throws RegraNegocioException {
        String nome = "produto_" + p.getId() + (bytes[0] == (byte) 0x89 ? ".png" : ".jpg");
        try {
            File pasta = new File("web", "img");
            pasta.mkdirs();
            Files.write(new File(pasta, nome).toPath(), bytes);
            String antigo = p.getImagem();
            if (antigo != null && antigo.startsWith("produto_") && !antigo.equals(nome)) new File(pasta, antigo).delete();
            p.setImagem(nome);
            s.produtos().modificar(p);
        } catch (IOException e) {
            throw new RegraNegocioException("Não foi possível gravar a imagem do produto.");
        }
    }

    private Map<String, String> form(HttpExchange ex) throws IOException {
        Map<String, String> f = new HashMap<>();
        for (String par : new String(ler(ex.getRequestBody()), StandardCharsets.UTF_8).split("&")) {
            String[] kv = par.split("=", 2);
            if (kv.length == 2) f.put(kv[0], URLDecoder.decode(kv[1], "UTF-8"));
        }
        return f;
    }

    private static String tx(Map<String, String> f, String chave) { return f.getOrDefault(chave, "").trim(); }

    private static int inteiro(Map<String, String> f, String chave) { return Integer.parseInt(tx(f, chave)); }

    private void estatico(HttpExchange ex) throws IOException {
        String caminho = ex.getRequestURI().getPath();
        if (caminho.equals("/")) caminho = "/index.html";
        File arq = new File("web", caminho.substring(1));
        if (caminho.contains("..") || !arq.isFile()) { json(ex, 404, "{\"erro\":\"não encontrado\"}"); return; }
        String n = arq.getName().toLowerCase();
        String tipo = n.endsWith(".html") ? "text/html; charset=utf-8" : n.endsWith(".png") ? "image/png"
                : n.endsWith(".jpg") ? "image/jpeg" : n.endsWith(".css") ? "text/css" : n.endsWith(".js") ? "text/javascript" : "application/octet-stream";
        enviar(ex, 200, tipo, Files.readAllBytes(arq.toPath()));
    }

    private static void json(HttpExchange ex, int cod, String corpo) throws IOException {
        enviar(ex, cod, "application/json; charset=utf-8", corpo.getBytes(StandardCharsets.UTF_8));
    }

    private static void enviar(HttpExchange ex, int cod, String tipo, byte[] dados) throws IOException {
        ex.getResponseHeaders().set("Content-Type", tipo);
        ex.sendResponseHeaders(cod, dados.length);
        try (OutputStream o = ex.getResponseBody()) { o.write(dados); }
    }

    private static byte[] ler(InputStream in) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] b = new byte[4096]; int n;
        while ((n = in.read(b)) > 0) o.write(b, 0, n);
        return o.toByteArray();
    }

    private static String q(String t) {
        if (t == null) t = "";
        StringBuilder b = new StringBuilder("\"");
        for (char c : t.toCharArray()) {
            if (c == '"' || c == '\\') b.append('\\').append(c);
            else if (c == '\n') b.append("\\n");
            else if (c < 32) b.append(' ');
            else b.append(c);
        }
        return b.append('"').toString();
    }
}
