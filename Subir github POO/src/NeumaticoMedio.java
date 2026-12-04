package cars;

import java.awt.Color;

public class NeumaticoMedio extends Neumatico {
    public NeumaticoMedio() {
        super("Medio (Medium)", new Color(240, 200, 20), 1.0, 1.0, 1.0);
    }

    @Override
    public void desgastar(double velocidadActual) {
        if (Math.abs(velocidadActual) > 0.5) {
            sumarDesgaste(0.014);
        }
    }
}