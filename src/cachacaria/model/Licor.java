package cachacaria.model;

public class Licor extends Bebida {
    private static final long serialVersionUID = 1L;

    private String sabor = "";

    public String getSabor() { return sabor; }
    public void setSabor(String sabor) { this.sabor = sabor; }

    @Override
    public String getCategoria() { return "Licor"; }

    @Override
    public String getDetalhes() { return "Sabor " + sabor + " | " + detalhesBase(); }
}
