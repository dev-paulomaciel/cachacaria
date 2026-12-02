package cachacaria.model;

public enum TipoCachaca {
    PRATA("Prata (branca)"),
    OURO("Ouro (amarelada)"),
    ENVELHECIDA("Envelhecida"),
    PREMIUM("Premium"),
    EXTRA_PREMIUM("Extra premium");

    private final String rotulo;

    TipoCachaca(String rotulo) { this.rotulo = rotulo; }

    @Override
    public String toString() { return rotulo; }
}
