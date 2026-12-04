package cars;

import java.awt.Color;

public class NeumaticoDuro extends Neumatico {
    public NeumaticoDuro() {
        super("Duro (Hard)", Color.WHITE, 0.88, 0.96, 0.90);
    }

    @Override
    public void desgastar(double velocidadActual) {
        if (Math.abs(velocidadActual) > 0.5) {
            sumarDesgaste(0.007);
        }
    }
}