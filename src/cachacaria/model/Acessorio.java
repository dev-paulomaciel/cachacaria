package cachacaria.model;

public class Acessorio extends Produto {
    private static final long serialVersionUID = 1L;

    private String tipoAcessorio = "";
    private String material = "";

    public String getTipoAcessorio() { return tipoAcessorio; }
    public void setTipoAcessorio(String tipoAcessorio) { this.tipoAcessorio = tipoAcessorio; }
    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    @Override
    public String getCategoria() { return "Acessório"; }

    @Override
    public String getDetalhes() {
        return tipoAcessorio + (material == null || material.isEmpty() ? "" : " | Material: " + material);
    }
}
