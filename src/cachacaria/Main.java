package cachacaria;

import cachacaria.view.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            configurarVisual();
            Sistema sistema;
            try {
                sistema = new Sistema();
            } catch (RuntimeException e) {
                JOptionPane.showMessageDialog(null, "Erro ao abrir os arquivos de dados:\n" + e.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
                return;
            }
            MainFrame janela = new MainFrame(sistema);
            janela.setVisible(true);
            if (sistema.produtos().listar().isEmpty()) {
                int r = JOptionPane.showConfirmDialog(janela,
                        "Ainda não há dados cadastrados.\nDeseja carregar dados de exemplo para conhecer o sistema?",
                        "Primeiro uso", JOptionPane.YES_NO_OPTION);
                if (r == JOptionPane.YES_OPTION) janela.carregarExemplos();
            }
        });
    }

    private static void configurarVisual() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
        }
    }
}
