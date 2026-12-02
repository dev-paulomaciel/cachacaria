package cachacaria.model;

public class Cachaca extends Bebida {
    private static final long serialVersionUID = 1L;

    private TipoCachaca tipo = TipoCachaca.PRATA;
    private String madeira = "";
    private int anosEnvelhecimento;
    private String alambique = "";
    private String lote = "";

    public TipoCachaca getTipo() { return tipo; }
    public void setTipo(TipoCachaca tipo) { this.tipo = tipo; }
    public String getMadeira() { return madeira; }
    public void setMadeira(String madeira) { this.madeira = madeira; }
    public int getAnosEnvelhecimento() { return anosEnvelhecimento; }
    public void setAnosEnvelhecimento(int anosEnvelhecimento) { this.anosEnvelhecimento = anosEnvelhecimento; }
    public String getAlambique() { return alambique; }
    public void setAlambique(String alambique) { this.alambique = alambique; }
    public String getLote() { return lote; }
    public void setLote(String lote) { this.lote = lote; }

    @Override
    public String getCategoria() { return "Cachaça"; }

    @Override
    public String getDetalhes() {
        StringBuilder sb = new StringBuilder(tipo.toString()).append(" | ").append(detalhesBase());
        if (anosEnvelhecimento > 0) sb.append(" | ").append(anosEnvelhecimento).append(anosEnvelhecimento == 1 ? " ano" : " anos");
        if (madeira != null && !madeira.isEmpty()) sb.append(" | Barril de ").append(madeira);
        if (alambique != null && !alambique.isEmpty()) sb.append(" | ").append(alambique);
        if (lote != null && !lote.isEmpty()) sb.append(" | Lote ").append(lote);
        return sb.toString();
    }
}
