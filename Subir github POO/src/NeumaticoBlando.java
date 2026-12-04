package cars;

import java.awt.Color;

public class NeumaticoBlando extends Neumatico {
    public NeumaticoBlando() {
        super("Blando (Soft)", new Color(220, 30, 30), 1.20, 1.08, 1.15);
    }

    @Override
    public void desgastar(double velocidadActual) {
        if (Math.abs(velocidadActual) > 0.5) {
            sumarDesgaste(0.025);
        }
    }
}