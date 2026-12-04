package cars;

import java.awt.Color;

public abstract class Neumatico {
    private final String nombre;
    private final Color colorBanda;
    private final double multiplicadorAceleracion;
    private final double multiplicadorVelocidadMax;
    private final double multiplicadorGiro;
    private double desgaste; // 0.0 a 100.0

    public Neumatico(String nombre, Color colorBanda, double multAcel, double multVelMax, double multGiro) {
        this.nombre = nombre;
        this.colorBanda = colorBanda;
        this.multiplicadorAceleracion = multAcel;
        this.multiplicadorVelocidadMax = multVelMax;
        this.multiplicadorGiro = multGiro;
        this.desgaste = 0.0;
    }

    public abstract void desgastar(double velocidadActual);

    public boolean estaPinchado() {
        return desgaste >= 100.0;
    }

    public double getFactorAgarre() {
        if (estaPinchado()) {
            return 0.30; // Pinchazo: agarre mínimo
        }
        return Math.max(0.65, 1.0 - (desgaste / 250.0));
    }

    protected void sumarDesgaste(double cantidad) {
        this.desgaste = Math.min(100.0, this.desgaste + cantidad);
    }

    public String getNombre() { return nombre; }
    public Color getColorBanda() { return colorBanda; }
    public double getMultiplicadorAceleracion() { return multiplicadorAceleracion; }
    public double getMultiplicadorVelocidadMax() { return multiplicadorVelocidadMax; }
    public double getMultiplicadorGiro() { return multiplicadorGiro; }
    public double getDesgaste() { return desgaste; }
}