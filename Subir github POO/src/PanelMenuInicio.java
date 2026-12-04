package cars;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;

public class PanelMenuInicio extends JPanel {

    public PanelMenuInicio(Consumer<Neumatico> alIniciarCarrera) {
        setPreferredSize(new Dimension(PanelCarrera.ANCHO, PanelCarrera.ALTO));
        setBackground(new Color(22, 24, 29));
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(12, 20, 12, 20);

        JLabel titulo = new JLabel("CARROS F1");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 48));
        titulo.setForeground(new Color(225, 30, 35));
        gbc.gridy = 0;
        add(titulo, gbc);

        JLabel subtitulo = new JLabel("Selecciona tu compuesto de neumáticos:");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 20));
        subtitulo.setForeground(Color.WHITE);
        gbc.gridy = 1;
        add(subtitulo, gbc);

        // Botones de selección de neumático
        JPanel panelLlantas = new JPanel();
        panelLlantas.setOpaque(false);

        JToggleButton btnBlando = crearBotonLlanta("BLANDO (Más agarre, alto desgaste)", new Color(220, 30, 30));
        JToggleButton btnMedio = crearBotonLlanta("MEDIO (Equilibrado)", new Color(240, 200, 20));
        JToggleButton btnDuro = crearBotonLlanta("DURO (Alta durabilidad)", Color.WHITE);
        btnMedio.setSelected(true); // Por defecto

        ButtonGroup grupo = new ButtonGroup();
        grupo.add(btnBlando);
        grupo.add(btnMedio);
        grupo.add(btnDuro);

        panelLlantas.add(btnBlando);
        panelLlantas.add(btnMedio);
        panelLlantas.add(btnDuro);

        gbc.gridy = 2;
        add(panelLlantas, gbc);

        // Botón JUGAR
        JButton btnJugar = new JButton("JUGAR");
        btnJugar.setFont(new Font("SansSerif", Font.BOLD, 24));
        btnJugar.setBackground(new Color(225, 30, 35));
        btnJugar.setForeground(Color.WHITE);
        btnJugar.setFocusPainted(false);
        btnJugar.setBorder(BorderFactory.createEmptyBorder(14, 48, 14, 48));

        btnJugar.addActionListener(e -> {
            Neumatico elegido;
            if (btnBlando.isSelected()) {
                elegido = new NeumaticoBlando();
            } else if (btnDuro.isSelected()) {
                elegido = new NeumaticoDuro();
            } else {
                elegido = new NeumaticoMedio();
            }
            alIniciarCarrera.accept(elegido);
        });

        gbc.gridy = 3;
        gbc.insets = new Insets(28, 20, 12, 20);
        add(btnJugar, gbc);
    }

    private JToggleButton crearBotonLlanta(String texto, Color colorBorde) {
        JToggleButton btn = new JToggleButton(texto);
        btn.setFont(new Font("SansSerif", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBackground(new Color(38, 42, 50));
        btn.setForeground(Color.WHITE);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(colorBorde, 3),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        return btn;
    }
}