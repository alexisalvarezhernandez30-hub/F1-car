package cars;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;

public class PanelCarrera extends JPanel {
    public static final int ANCHO = 1000;
    public static final int ALTO = 700;

    public static final String RUTA_CIRCUITO = "C:/Users/aleco/Downloads/imagen3.png";
    public static final String RUTA_SPRITE_AUTO = "C:/Users/aleco/Downloads/ferrari_f1_sprite.png";

    private static final double POS_INICIAL_X = 870.0;
    private static final double POS_INICIAL_Y = 325.0;
    private static final double ANGULO_INICIAL = Math.PI / 2;

    private final Circuito circuito;
    private AutoJugador autoJugador;
    private final ControlTeclado controlTeclado;
    private final JButton botonStartStop;
    private Timer bucleJuego;

    private String mensajeRadio = "Pulsa START para iniciar el cronómetro.";
    private int tiempoMensajeRadio = 300;

    private boolean vueltaEnCurso = false;
    private int vueltasCompletadas = 0;
    private boolean pasoCheckpoint = false;
    private boolean enMetaAnterior = false;
    private long inicioVueltaMs = 0;
    private long ultimoTiempoVueltaMs = 0;
    private long mejorTiempoVueltaMs = 0;

    public PanelCarrera(Neumatico neumaticoElegido) {
        setLayout(null);
        setPreferredSize(new Dimension(ANCHO, ALTO));
        setBackground(new Color(34, 139, 34));
        setFocusable(true);

        Neumatico inicial = (neumaticoElegido != null) ? neumaticoElegido : new NeumaticoMedio();

        this.circuito = new Circuito(RUTA_CIRCUITO, ANCHO, ALTO);
        this.autoJugador = new AutoJugador(POS_INICIAL_X, POS_INICIAL_Y, ANGULO_INICIAL,
                                           ANCHO, ALTO, RUTA_SPRITE_AUTO, inicial);
        this.controlTeclado = new ControlTeclado();
        addKeyListener(controlTeclado);

        this.botonStartStop = new JButton("START");
        this.botonStartStop.setBounds(540, 15, 110, 36);
        this.botonStartStop.setForeground(Color.WHITE);
        this.botonStartStop.setFont(new Font("SansSerif", Font.BOLD, 13));
        this.botonStartStop.setFocusPainted(false);
        configurarAparienciaBoton();

        this.botonStartStop.addActionListener(e -> {
            if (!autoJugador.estaDestruido()) {
                alternarStartStop();
            }
            requestFocusInWindow();
        });
        add(this.botonStartStop);

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int code = e.getKeyCode();

                if (!autoJugador.estaDestruido() && code == KeyEvent.VK_ENTER) {
                    alternarStartStop();
                }

                if (!autoJugador.estaDestruido()) {
                    if (code == KeyEvent.VK_1) {
                        autoJugador.cambiarNeumatico(new NeumaticoBlando());
                        mostrarRadio("Neumático BLANDO montado (+25% reparación).");
                    } else if (code == KeyEvent.VK_2) {
                        autoJugador.cambiarNeumatico(new NeumaticoMedio());
                        mostrarRadio("Neumático MEDIO montado (+25% reparación).");
                    } else if (code == KeyEvent.VK_3) {
                        autoJugador.cambiarNeumatico(new NeumaticoDuro());
                        mostrarRadio("Neumático DURO montado (+25% reparación).");
                    }
                }

                if (code == KeyEvent.VK_R && autoJugador.estaDestruido()) {
                    autoJugador = new AutoJugador(POS_INICIAL_X, POS_INICIAL_Y, ANGULO_INICIAL,
                                                  ANCHO, ALTO, RUTA_SPRITE_AUTO, new NeumaticoMedio());
                    detenerYReiniciarReloj();
                    vueltasCompletadas = 0;
                    enMetaAnterior = false;
                    ultimoTiempoVueltaMs = 0;
                    mejorTiempoVueltaMs = 0;
                    mostrarRadio("Reparado. Pulsa START para iniciar el cronómetro.");
                }
            }
        });
    }

    private void alternarStartStop() {
        if (!vueltaEnCurso) {
            iniciarNuevaVueltaEnCiclo();
            mostrarRadio("Cronómetro iniciado (STOP para detener).");
        } else {
            detenerYReiniciarReloj();
            mostrarRadio("Cronómetro detenido y reiniciado.");
        }
    }

    private void iniciarNuevaVueltaEnCiclo() {
        this.vueltaEnCurso = true;
        this.pasoCheckpoint = false;
        this.inicioVueltaMs = System.currentTimeMillis();
        configurarAparienciaBoton();
    }

    private void detenerYReiniciarReloj() {
        this.vueltaEnCurso = false;
        this.pasoCheckpoint = false;
        this.inicioVueltaMs = 0;
        configurarAparienciaBoton();
    }

    private void configurarAparienciaBoton() {
        if (vueltaEnCurso) {
            botonStartStop.setText("STOP");
            botonStartStop.setBackground(new Color(200, 45, 45));
        } else {
            botonStartStop.setText("START");
            botonStartStop.setBackground(new Color(25, 165, 65));
        }
    }

    private void mostrarRadio(String texto) {
        this.mensajeRadio = texto;
        this.tiempoMensajeRadio = 220;
    }

    public void iniciarBucle() {
        requestFocusInWindow();
        if (bucleJuego != null && bucleJuego.isRunning()) {
            return;
        }

        detenerYReiniciarReloj();

        bucleJuego = new Timer(16, e -> {
            actualizarJuego();
            repaint();
        });
        bucleJuego.start();
    }

    public void detenerBucle() {
        if (bucleJuego != null) {
            bucleJuego.stop();
        }
    }

    private void actualizarJuego() {
        autoJugador.actualizar(
            controlTeclado.isArriba(),
            controlTeclado.isAbajo(),
            controlTeclado.isIzquierda(),
            controlTeclado.isDerecha(),
            circuito
        );

        if (!autoJugador.estaDestruido() && vueltaEnCurso) {
            double ax = autoJugador.getX();
            double ay = autoJugador.getY();

            if (circuito.estaEnCheckpoint(ax, ay)) {
                pasoCheckpoint = true;
            }

            boolean enMetaAhora = circuito.estaEnMeta(ax, ay);
            if (enMetaAhora && !enMetaAnterior && pasoCheckpoint) {
                long ahora = System.currentTimeMillis();
                ultimoTiempoVueltaMs = ahora - inicioVueltaMs;

                if (mejorTiempoVueltaMs == 0 || ultimoTiempoVueltaMs < mejorTiempoVueltaMs) {
                    mejorTiempoVueltaMs = ultimoTiempoVueltaMs;
                }

                vueltasCompletadas++;
                iniciarNuevaVueltaEnCiclo();
                mostrarRadio("Vuelta " + vueltasCompletadas + ": " + formatearTiempo(ultimoTiempoVueltaMs) + " | Nueva vuelta iniciada");
            }
            enMetaAnterior = enMetaAhora;
        }

        if (tiempoMensajeRadio > 0) {
            tiempoMensajeRadio--;
        } else if (autoJugador.getNeumaticoActual().estaPinchado()) {
            mensajeRadio = "¡PINCHAZO! Pulsa [1], [2] o [3] para cambiar llantas.";
        } else if (autoJugador.getNeumaticoActual().getDesgaste() > 75.0) {
            mensajeRadio = "Desgaste alto (>75%). Considera cambiar compuesto.";
        } else {
            mensajeRadio = "";
        }
    }

    private String formatearTiempo(long ms) {
        long totalSegundos = ms / 1000;
        long minutos = totalSegundos / 60;
        long segundos = totalSegundos % 60;
        long milesimas = (ms % 1000) / 10;
        return String.format("%02d:%02d.%02d", minutos, segundos, milesimas);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        circuito.dibujar(g);
        autoJugador.dibujar(g);

        Neumatico n = autoJugador.getNeumaticoActual();

        g.setColor(new Color(0, 0, 0, 180));
        g.fillRoundRect(15, 15, 290, 92, 12, 12);

        g.setColor(n.getColorBanda());
        g.fillOval(25, 26, 16, 16);

        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.drawString("Neumático: " + n.getNombre(), 50, 35);

        String estadoLlanta = n.estaPinchado()
                ? "Desgaste: 100% (¡PINCHADO!)"
                : String.format("Desgaste: %.1f%%", n.getDesgaste());
        g.setColor(n.estaPinchado() ? Color.RED : Color.WHITE);
        g.drawString(estadoLlanta, 50, 53);

        double vida = autoJugador.getVida();
        g.setColor(vida > 40 ? new Color(80, 220, 100) : Color.ORANGE);
        g.drawString(String.format("Integridad auto: %.0f%%", vida), 25, 74);

        g.setColor(Color.LIGHT_GRAY);
        g.drawString("Superficie: " + autoJugador.getSuperficieActual(), 25, 93);

        long tiempoActualVuelta = (!autoJugador.estaDestruido() && vueltaEnCurso && inicioVueltaMs > 0)
                ? (System.currentTimeMillis() - inicioVueltaMs)
                : 0;
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRoundRect(745, 15, 240, 108, 12, 12);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 13));
        g.drawString("Vueltas: " + vueltasCompletadas, 760, 35);
        g.drawString("Reloj: " + (vueltaEnCurso ? "CICLO ACTIVO" : "DETENIDO"), 760, 53);
        g.drawString("Vuelta actual: " + formatearTiempo(tiempoActualVuelta), 760, 71);
        g.drawString("Última vuelta: " + (ultimoTiempoVueltaMs > 0 ? formatearTiempo(ultimoTiempoVueltaMs) : "--:--.--"), 760, 89);
        g.drawString("Mejor vuelta: " + (mejorTiempoVueltaMs > 0 ? formatearTiempo(mejorTiempoVueltaMs) : "--:--.--"), 760, 107);

        if (!mensajeRadio.isEmpty()) {
            g.setColor(new Color(15, 15, 20, 210));
            g.fillRoundRect(315, 60, 415, 34, 10, 10);
            g.setColor(new Color(255, 210, 60));
            g.setFont(new Font("SansSerif", Font.BOLD, 12));
            g.drawString("RADIO: " + mensajeRadio, 325, 82);
        }

        if (autoJugador.estaDestruido()) {
            g.setColor(new Color(0, 0, 0, 200));
            g.fillRect(0, 0, ANCHO, ALTO);
            g.setColor(new Color(230, 40, 40));
            g.setFont(new Font("SansSerif", Font.BOLD, 38));
            g.drawString("MONOPLAZA DESTRUIDO (DNF)", 230, 320);
            g.setColor(Color.WHITE);
            g.setFont(new Font("SansSerif", Font.PLAIN, 18));
            g.drawString("Presiona [R] para reparar y volver a pista", 315, 360);
        }
    }
}