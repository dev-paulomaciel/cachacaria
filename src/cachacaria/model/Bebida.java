package cachacaria.model;

import java.util.Locale;

public abstract class Bebida extends Produto {
    private static final long serialVersionUID = 1L;

    private int volumeMl;
    private double teorAlcoolico;

    public int getVolumeMl() { return volumeMl; }
    public void setVolumeMl(int volumeMl) { this.volumeMl = volumeMl; }
    public double getTeorAlcoolico() { return teorAlcoolico; }
    public void setTeorAlcoolico(double teorAlcoolico) { this.teorAlcoolico = teorAlcoolico; }

    @Override
    public boolean isAlcoolico() { return teorAlcoolico > 0; }

    protected String detalhesBase() {
        return volumeMl + " ml, " + String.format(new Locale("pt", "BR"), "%.1f", teorAlcoolico) + "% vol.";
    }
}
