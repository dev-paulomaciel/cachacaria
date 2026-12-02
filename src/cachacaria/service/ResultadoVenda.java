package cachacaria.service;

import cachacaria.model.Venda;

import java.util.List;

public class ResultadoVenda {
    private final Venda venda;
    private final List<String> alertas;

    public ResultadoVenda(Venda venda, List<String> alertas) {
        this.venda = venda;
        this.alertas = alertas;
    }

    public Venda getVenda() { return venda; }
    public List<String> getAlertas() { return alertas; }
}
