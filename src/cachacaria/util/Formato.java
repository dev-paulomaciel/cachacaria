package cachacaria.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Locale;

public final class Formato {
    private Formato() { }

    private static final Locale BR = new Locale("pt", "BR");
    private static final DateTimeFormatter DATA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final DateTimeFormatter DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static String moeda(double valor) {
        return NumberFormat.getCurrencyInstance(BR).format(valor).replace('\u00A0', ' ');
    }

    public static String numero(double valor) {
        return String.format(BR, "%.2f", valor);
    }

    public static String data(LocalDate d) {
        return d == null ? "" : DATA.format(d);
    }

    public static String dataHora(LocalDateTime d) {
        return d == null ? "" : DATA_HORA.format(d);
    }

    public static LocalDate parseData(String texto) {
        return LocalDate.parse(texto.trim(), DATA);
    }

    public static double parseNumero(String texto) {
        String t = texto.trim().replace("R$", "").replace(" ", "");
        if (t.contains(",")) t = t.replace(".", "").replace(",", ".");
        return Double.parseDouble(t);
    }
}
