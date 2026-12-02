package cachacaria.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Compra extends Entidade {
    private static final long serialVersionUID = 1L;

    private LocalDateTime data;
    private int fornecedorId;
    private String fornecedorNome;
    private List<Item> itens = new ArrayList<>();

    public LocalDateTime getData() { return data; }
    public void setData(LocalDateTime data) { this.data = data; }
    public int getFornecedorId() { return fornecedorId; }
    public void setFornecedorId(int fornecedorId) { this.fornecedorId = fornecedorId; }
    public String getFornecedorNome() { return fornecedorNome; }
    public void setFornecedorNome(String fornecedorNome) { this.fornecedorNome = fornecedorNome; }
    public List<Item> getItens() { return itens; }
    public void setItens(List<Item> itens) { this.itens = itens; }

    public double getTotal() {
        double total = 0;
        for (Item i : itens) total += i.getSubtotal();
        return total;
    }

    public int getQuantidadeItens() {
        int q = 0;
        for (Item i : itens) q += i.getQuantidade();
        return q;
    }
}
