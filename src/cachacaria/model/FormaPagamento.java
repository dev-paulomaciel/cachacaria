package cachacaria.model;

public enum FormaPagamento {
    DINHEIRO("Dinheiro"),
    PIX("Pix"),
    DEBITO("Cartão de débito"),
    CREDITO("Cartão de crédito");

    private final String rotulo;

    FormaPagamento(String rotulo) { this.rotulo = rotulo; }

    @Override
    public String toString() { return rotulo; }
}
