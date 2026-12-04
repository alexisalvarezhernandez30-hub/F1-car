package cars;

import javax.swing.SwingUtilities;

public class PruebaCarros {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(VentanaJuego::new);
    }
}