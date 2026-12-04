package cars;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class ControlTeclado extends KeyAdapter {
    private boolean arriba;
    private boolean abajo;
    private boolean izquierda;
    private boolean derecha;

    @Override
    public void keyPressed(KeyEvent e) {
        actualizarTecla(e.getKeyCode(), true);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        actualizarTecla(e.getKeyCode(), false);
    }

    private void actualizarTecla(int codigo, boolean presionada) {
        switch (codigo) {
            case KeyEvent.VK_W, KeyEvent.VK_UP -> arriba = presionada;
            case KeyEvent.VK_S, KeyEvent.VK_DOWN -> abajo = presionada;
            case KeyEvent.VK_A, KeyEvent.VK_LEFT -> izquierda = presionada;
            case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> derecha = presionada;
            default -> { }
        }
    }

    public boolean isArriba() {
        return arriba;
    }

    public boolean isAbajo() {
        return abajo;
    }

    public boolean isIzquierda() {
        return izquierda;
    }

    public boolean isDerecha() {
        return derecha;
    }
}