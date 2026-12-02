package cachacaria.model;

import java.io.Serializable;

public class Item implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int produtoId;
    private final String produtoNome;
    private int quantidade;
    private final double precoUnitario;
    private final double custoUnitario;

    public Item(int produtoId, String produtoNome, int quantidade, double precoUnitario, double custoUnitario) {
        this.produtoId = produtoId;
        this.produtoNome = produtoNome;
        this.quantidade = quantidade;
        this.precoUnitario = precoUnitario;
        this.custoUnitario = custoUnitario;
    }

    public static Item deVenda(Produto p, int quantidade) {
        return new Item(p.getId(), p.getNome(), quantidade, p.getPrecoVenda(), p.getPrecoCusto());
    }

    public static Item deCompra(Produto p, int quantidade, double custoPago) {
        return new Item(p.getId(), p.getNome(), quantidade, custoPago, custoPago);
    }

    public int getProdutoId() { return produtoId; }
    public String getProdutoNome() { return produtoNome; }
    public int getQuantidade() { return quantidade; }
    public void setQuantidade(int quantidade) { this.quantidade = quantidade; }
    public double getPrecoUnitario() { return precoUnitario; }
    public double getCustoUnitario() { return custoUnitario; }
    public double getSubtotal() { return precoUnitario * quantidade; }
}
