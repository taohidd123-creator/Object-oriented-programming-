 /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package View; // sesuaikan dengan nama package kamu

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

public class GradientPanel extends JPanel {
    private Color colorStart = new Color(185, 28, 28); // Merah atas
    private Color colorEnd = new Color(0, 10, 0);   // Marun bawah

    public GradientPanel() {
        setOpaque(false);
    }

    /**
     *
     * @param g
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        
        // Gradasi vertikal dari atas (0) ke bawah (getHeight())
        GradientPaint gp = new GradientPaint(0, 0, colorStart, 0, getHeight(), colorEnd);
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, getWidth(), getHeight());
    }

    // Getter & Setter agar warna bisa diubah lewat Properties NetBeans
    public Color getColorStart() { return colorStart; }
    public void setColorStart(Color colorStart) { this.colorStart = colorStart; repaint(); }

    public Color getColorEnd() { return colorEnd; }
    public void setColorEnd(Color colorEnd) { this.colorEnd = colorEnd; repaint(); }
}