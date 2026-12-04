package cars;

import javax.swing.JFrame;

public class VentanaJuego extends JFrame {
    public VentanaJuego() {
        setTitle("Carros F1");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        PanelMenuInicio menu = new PanelMenuInicio(this::iniciarCarrera);
        setContentPane(menu);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void iniciarCarrera(Neumatico neumaticoElegido) {
        PanelCarrera panelCarrera = new PanelCarrera(neumaticoElegido);
        setContentPane(panelCarrera);
        revalidate();
        repaint();
        panelCarrera.iniciarBucle();
    }
}