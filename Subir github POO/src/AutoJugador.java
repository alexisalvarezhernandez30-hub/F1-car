package cars;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class AutoJugador {
    private double x;
    private double y;
    private double angulo;
    private double velocidad;
    private double vida; // 100.0 a 0.0

    private final int anchoAuto = 40;
    private final int altoAuto = 22;
    private final int limiteAncho;
    private final int limiteAlto;

    private int cooldownChoque = 0;
    private Superficie superficieActual = Superficie.ASFALTO;
    private Image spriteAuto;
    private Neumatico neumaticoActual;

    public AutoJugador(double x, double y, double anguloInicial, int limiteAncho, int limiteAlto,
                       String rutaSpriteWindows, Neumatico neumaticoInicial) {
        this.x = x;
        this.y = y;
        this.angulo = anguloInicial;
        this.velocidad = 0.0;
        this.vida = 100.0;
        this.limiteAncho = limiteAncho;
        this.limiteAlto = limiteAlto;
        this.neumaticoActual = neumaticoInicial;
        cargarSprite(rutaSpriteWindows);
    }

    private void cargarSprite(String rutaSpriteWindows) {
        if (rutaSpriteWindows == null || rutaSpriteWindows.isBlank()) return;
        String rutaLimpia = rutaSpriteWindows.replace("\"", "").trim();
        File archivo = new File(rutaLimpia);
        if (!archivo.exists()) return;
        try {
            this.spriteAuto = ImageIO.read(archivo);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void actualizar(boolean arriba, boolean abajo, boolean izquierda, boolean derecha, Circuito circuito) {
        if (cooldownChoque > 0) cooldownChoque--;

        if (estaDestruido()) {
            velocidad = 0;
            return;
        }

        double agarre = neumaticoActual.getFactorAgarre();
        double factorVida = Math.max(0.50, vida / 100.0);

        double aceleracion = 0.25 * neumaticoActual.getMultiplicadorAceleracion() * agarre;
        double velocidadMaxima = 6.5 * neumaticoActual.getMultiplicadorVelocidadMax() * factorVida;
        double giro = 0.055 * neumaticoActual.getMultiplicadorGiro() * agarre;
        double friccion = 0.96;

        if (neumaticoActual.estaPinchado()) {
            velocidadMaxima *= 0.35;
            if (Math.abs(velocidad) > 0.5) {
                angulo += (Math.random() - 0.5) * 0.03;
            }
        }

        if (superficieActual == Superficie.CESPED) {
            velocidadMaxima *= 0.45;
            aceleracion *= 0.60;
            friccion = 0.90;
        }

        if (arriba) {
            velocidad = Math.min(velocidadMaxima, velocidad + aceleracion);
        } else if (abajo) {
            velocidad = Math.max(-velocidadMaxima * 0.6, velocidad - aceleracion);
        } else {
            velocidad *= friccion;
            if (Math.abs(velocidad) < 0.05) velocidad = 0;
        }

        if (Math.abs(velocidad) > 0.1) {
            double direccionGiro = (velocidad >= 0) ? 1.0 : -1.0;
            if (izquierda) angulo -= giro * direccionGiro;
            if (derecha) angulo += giro * direccionGiro;
        }

        double siguienteX = x + Math.cos(angulo) * velocidad;
        double siguienteY = y + Math.sin(angulo) * velocidad;

        Superficie siguienteSuperficie = circuito.detectarSuperficie(siguienteX, siguienteY);

        // Bloquea tanto el muro exterior como subirse a la zona de boxes
        if (siguienteSuperficie == Superficie.MURO || siguienteSuperficie == Superficie.BOXES) {
            if (siguienteSuperficie == Superficie.MURO) {
                aplicarDanioChoque(Math.abs(velocidad));
            }
            velocidad = -velocidad * 0.40;
            x = Math.max(24, Math.min(limiteAncho - 24, x));
            y = Math.max(24, Math.min(limiteAlto - 24, y));
            superficieActual = circuito.detectarSuperficie(x, y);
        } else {
            x = siguienteX;
            y = siguienteY;
            superficieActual = siguienteSuperficie;
        }

        double factorDesgaste = (superficieActual == Superficie.CESPED) ? 2.0 : 1.0;
        neumaticoActual.desgastar(velocidad * factorDesgaste);
    }

    private void aplicarDanioChoque(double velocidadImpacto) {
        if (cooldownChoque > 0) return;
        double danio = Math.max(5.0, velocidadImpacto * 4.5);
        vida = Math.max(0.0, vida - danio);
        cooldownChoque = 25;
    }

    public void cambiarNeumatico(Neumatico nuevoNeumatico) {
        this.neumaticoActual = nuevoNeumatico;
        this.vida = Math.min(100.0, this.vida + 25.0);
    }

    public boolean estaDestruido() {
        return vida <= 0.0;
    }

    public void dibujar(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        AffineTransform transformacionAnterior = g2d.getTransform();

        g2d.translate(x, y);
        g2d.rotate(angulo);

        if (spriteAuto != null) {
            g2d.drawImage(spriteAuto, -anchoAuto / 2, -altoAuto / 2, anchoAuto, altoAuto, null);
        } else {
            g2d.setColor(new Color(220, 25, 30));
            g2d.fillRoundRect(-anchoAuto / 2, -altoAuto / 2, anchoAuto, altoAuto, 6, 6);
        }

        g2d.setTransform(transformacionAnterior);
        g2d.dispose();
    }

    public Neumatico getNeumaticoActual() { return neumaticoActual; }
    public double getVida() { return vida; }
    public Superficie getSuperficieActual() { return superficieActual; }
    public double getX() { return x; }
    public double getY() { return y; }
}