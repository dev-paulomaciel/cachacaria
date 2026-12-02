package cachacaria.model;

public abstract class Produto extends Entidade {
    private static final long serialVersionUID = 1L;

    private String nome;
    private double precoCusto;
    private double precoVenda;
    private int estoque;
    private int estoqueMinimo;
    private String imagem;

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public double getPrecoCusto() { return precoCusto; }
    public void setPrecoCusto(double precoCusto) { this.precoCusto = precoCusto; }
    public double getPrecoVenda() { return precoVenda; }
    public void setPrecoVenda(double precoVenda) { this.precoVenda = precoVenda; }
    public int getEstoque() { return estoque; }
    public void setEstoque(int estoque) { this.estoque = estoque; }
    public int getEstoqueMinimo() { return estoqueMinimo; }
    public void setEstoqueMinimo(int estoqueMinimo) { this.estoqueMinimo = estoqueMinimo; }

    public String getImagem() { return imagem; }
    public void setImagem(String imagem) { this.imagem = imagem; }

    public boolean isEstoqueBaixo() { return estoque < estoqueMinimo; }

    public boolean isAlcoolico() { return false; }

    public abstract String getCategoria();

    public abstract String getDetalhes();

    @Override
    public String toString() { return nome; }
}
