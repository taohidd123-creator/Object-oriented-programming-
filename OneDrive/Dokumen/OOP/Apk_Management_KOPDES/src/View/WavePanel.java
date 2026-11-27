/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package View;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.JPanel;

public class WavePanel extends JPanel {
    public WavePanel() {
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Lapisan 1: Gelombang pink/merah pudar di belakang
        Path2D waveBack = new Path2D.Double();
        waveBack.moveTo(0, h * 0.45);
        waveBack.curveTo(w * 0.25, h * 0.05, w * 0.55, h * 0.85, w, h * 0.30);
        waveBack.lineTo(w, h);
        waveBack.lineTo(0, h);
        waveBack.closePath();
        g2.setColor(new Color(185, 28, 28, 85)); // Merah transparan
        g2.fill(waveBack);

        // Lapisan 2: Gelombang merah tua solid di depan
        Path2D waveFront = new Path2D.Double();
        waveFront.moveTo(0, h * 0.65);
        waveFront.curveTo(w * 0.35, h * 0.95, w * 0.65, h * 0.20, w, h * 0.55);
        waveFront.lineTo(w, h);
        waveFront.lineTo(0, h);
        waveFront.closePath();
        g2.setColor(new Color(165, 28, 28)); // Merah solid
        g2.fill(waveFront);
    }
}
