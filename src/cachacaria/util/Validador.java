package cachacaria.util;

public final class Validador {
    private Validador() { }

    public static String somenteDigitos(String s) {
        return s == null ? "" : s.replaceAll("\\D", "");
    }

    public static boolean cpfValido(String cpf) {
        String d = somenteDigitos(cpf);
        if (d.length() != 11 || d.matches("(\\d)\\1{10}")) return false;
        return digitoCpf(d, 9) == d.charAt(9) - '0' && digitoCpf(d, 10) == d.charAt(10) - '0';
    }

    private static int digitoCpf(String d, int n) {
        int soma = 0;
        for (int i = 0; i < n; i++) soma += (d.charAt(i) - '0') * (n + 1 - i);
        int r = (soma * 10) % 11;
        return r == 10 ? 0 : r;
    }

    public static String formatarCpf(String cpf) {
        String d = somenteDigitos(cpf);
        return d.substring(0, 3) + "." + d.substring(3, 6) + "." + d.substring(6, 9) + "-" + d.substring(9);
    }

    public static boolean telefoneValido(String telefone) {
        return somenteDigitos(telefone).length() == 11;
    }

    public static String formatarTelefone(String telefone) {
        String d = somenteDigitos(telefone);
        return "(" + d.substring(0, 2) + ") " + d.charAt(2) + " " + d.substring(3, 7) + "-" + d.substring(7);
    }

    public static boolean cnpjValido(String cnpj) {
        String d = somenteDigitos(cnpj);
        if (d.length() != 14 || d.matches("(\\d)\\1{13}")) return false;
        return digitoCnpj(d, 12) == d.charAt(12) - '0' && digitoCnpj(d, 13) == d.charAt(13) - '0';
    }

    private static int digitoCnpj(String d, int n) {
        int[] pesos12 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int[] pesos13 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int[] pesos = (n == 12) ? pesos12 : pesos13;
        int soma = 0;
        for (int i = 0; i < n; i++) soma += (d.charAt(i) - '0') * pesos[i];
        int r = soma % 11;
        return r < 2 ? 0 : 11 - r;
    }

    public static String formatarCnpj(String cnpj) {
        String d = somenteDigitos(cnpj);
        return d.substring(0, 2) + "." + d.substring(2, 5) + "." + d.substring(5, 8) + "/"
                + d.substring(8, 12) + "-" + d.substring(12);
    }
}
