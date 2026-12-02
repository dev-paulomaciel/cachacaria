package cachacaria.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Venda extends Entidade {
    private static final long serialVersionUID = 1L;

    private LocalDateTime data;
    private int clienteId;
    private String clienteNome;
    private String clienteCpf;
    private FormaPagamento formaPagamento;
    private List<Item> itens = new ArrayList<>();

    public LocalDateTime getData() { return data; }
    public void setData(LocalDateTime data) { this.data = data; }
    public int getClienteId() { return clienteId; }
    public void setClienteId(int clienteId) { this.clienteId = clienteId; }
    public String getClienteNome() { return clienteNome; }
    public void setClienteNome(String clienteNome) { this.clienteNome = clienteNome; }
    public String getClienteCpf() { return clienteCpf; }
    public void setClienteCpf(String clienteCpf) { this.clienteCpf = clienteCpf; }
    public FormaPagamento getFormaPagamento() { return formaPagamento; }
    public void setFormaPagamento(FormaPagamento formaPagamento) { this.formaPagamento = formaPagamento; }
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
