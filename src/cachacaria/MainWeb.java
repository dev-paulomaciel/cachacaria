package cachacaria;

import cachacaria.util.DadosExemplo;
import cachacaria.web.Servidor;

import java.awt.Desktop;
import java.net.URI;

public class MainWeb {
    public static void main(String[] args) throws Exception {
        Sistema sistema = new Sistema();
        if (args.length > 0 && args[0].equals("--exemplo") && sistema.produtos().listar().isEmpty()) DadosExemplo.carregar(sistema);
        new Servidor(sistema).iniciar(8080);
        System.out.println("Sistema de Gestão Sabor do Una no ar: http://localhost:8080  (Ctrl+C para encerrar)");
        try { Desktop.getDesktop().browse(new URI("http://localhost:8080")); } catch (Exception e) {  }
    }
}
