package cachacaria.service;

public class Ranking {
    private final String nome;
    private int quantidade;
    private double valor;

    public Ranking(String nome) { this.nome = nome; }

    public void somar(int quantidade, double valor) {
        this.quantidade += quantidade;
        this.valor += valor;
    }

    public String getNome() { return nome; }
    public int getQuantidade() { return quantidade; }
    public double getValor() { return valor; }
}
