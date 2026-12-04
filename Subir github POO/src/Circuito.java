package cars;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class Circuito {
    private BufferedImage imagenEscalada;
    private final int ancho;
    private final int alto;
    private final Rectangle zonaBoxes;
    private final Rectangle lineaMeta;
    private final Rectangle checkpointMedio;

    public Circuito(String rutaImagen, int ancho, int alto) {
        this.ancho = ancho;
        this.alto = alto;
        this.zonaBoxes = new Rectangle(300, 520, 380, 45);
        // Checadores horizontales (ancho > alto)
        this.lineaMeta = new Rectangle(840, 345, 110, 24);
        this.checkpointMedio = new Rectangle(90, 313, 110, 24);
        cargarImagen(rutaImagen);
    }

    private void cargarImagen(String rutaImagen) {
        if (rutaImagen == null || rutaImagen.isBlank()) return;
        String rutaLimpia = rutaImagen.replace("\"", "").trim();
        File archivo = new File(rutaLimpia);
        if (!archivo.exists()) return;

        try {
            Image original = ImageIO.read(archivo);
            this.imagenEscalada = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);

            Graphics2D g2d = this.imagenEscalada.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.drawImage(original, 0, 0, ancho, alto, null);
            g2d.dispose();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public Superficie detectarSuperficie(double x, double y) {
        int px = (int) Math.round(x);
        int py = (int) Math.round(y);

        if (px <= 22 || px >= ancho - 22 || py <= 22 || py >= alto - 22) {
            return Superficie.MURO;
        }

        if (zonaBoxes.contains(px, py)) {
            return Superficie.BOXES;
        }

        if (imagenEscalada == null) {
            return Superficie.ASFALTO;
        }

        Color c = new Color(imagenEscalada.getRGB(px, py));
        int r = c.getRed();
        int g = c.getGreen();
        int b = c.getBlue();

        if (g > r + 18 && g > b + 18) {
            return Superficie.CESPED;
        }

        return Superficie.ASFALTO;
    }

    public boolean estaEnCheckpoint(double x, double y) {
        return checkpointMedio.contains((int) Math.round(x), (int) Math.round(y));
    }

    public boolean estaEnMeta(double x, double y) {
        return lineaMeta.contains((int) Math.round(x), (int) Math.round(y));
    }

    public Rectangle getZonaBoxes() {
        return zonaBoxes;
    }

    public void dibujar(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (imagenEscalada != null) {
            g2d.drawImage(imagenEscalada, 0, 0, null);
        } else {
            g2d.setColor(new Color(34, 139, 34));
            g2d.fillRect(0, 0, ancho, alto);
        }

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
        g2d.setColor(new Color(0, 200, 255));
        g2d.fillRect(checkpointMedio.x, checkpointMedio.y, checkpointMedio.width, checkpointMedio.height);

        g2d.setColor(new Color(255, 215, 0));
        g2d.fillRect(lineaMeta.x, lineaMeta.y, lineaMeta.width, lineaMeta.height);

        g2d.setComposite(AlphaComposite.SrcOver);
        g2d.setStroke(new BasicStroke(2f));
        g2d.setColor(Color.CYAN);
        g2d.drawRect(checkpointMedio.x, checkpointMedio.y, checkpointMedio.width, checkpointMedio.height);

        g2d.setColor(Color.YELLOW);
        g2d.drawRect(lineaMeta.x, lineaMeta.y, lineaMeta.width, lineaMeta.height);

        g2d.dispose();
    }
}