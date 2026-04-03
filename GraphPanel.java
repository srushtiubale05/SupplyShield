// __ui__/GraphPanel.java
package uri;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.*;

import graph.VisualNode;
import graph.VisualEdge;

public class GraphPanel extends JPanel implements MouseMotionListener {

    java.util.List<VisualNode> nodes = new ArrayList<>();
    java.util.List<VisualEdge> edges = new ArrayList<>();

    String hoverText = "";

    /* -------- PALETTE -------- */
    private static final Color BG_DARK       = new Color(10, 12, 20);
    private static final Color GRID_COLOR    = new Color(0, 210, 255, 8);
    private static final Color ACCENT_CYAN   = new Color(0, 210, 255);
    private static final Color ACCENT_VIOLET = new Color(130, 80, 255);
    private static final Color ACCENT_GOLD   = new Color(255, 195, 60);
    private static final Color TEXT_PRIMARY  = new Color(220, 230, 255);
    private static final Color TEXT_MUTED    = new Color(100, 120, 165);
    private static final Color EDGE_COLOR    = new Color(0, 210, 255, 55);
    private static final Color EDGE_HOVER    = new Color(255, 195, 60, 200);
    private static final Color NODE_FILL     = new Color(22, 28, 48);
    private static final Color NODE_BORDER   = new Color(0, 210, 255, 180);
    private static final Color NODE_GLOW     = new Color(0, 210, 255, 30);

    /* Hover state */
    private int hoverEdgeSource = -1;
    private int hoverEdgeDest   = -1;
    private int tooltipX = 0, tooltipY = 0;

    /* Node type colors */
    private static final Map<String, Color> TYPE_COLORS = new LinkedHashMap<>();
    static {
        TYPE_COLORS.put("Supplier",  new Color(0, 210, 255));
        TYPE_COLORS.put("Factory",   new Color(130, 80, 255));
        TYPE_COLORS.put("Warehouse", new Color(255, 195, 60));
        TYPE_COLORS.put("Retailer",  new Color(80, 220, 140));
    }

    public GraphPanel() {
        setBackground(BG_DARK);
        addMouseMotionListener(this);
    }

    public void setData(java.util.List<VisualNode> n, java.util.List<VisualEdge> e) {
        nodes = n;
        edges = e;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,        RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,   RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING,           RenderingHints.VALUE_RENDER_QUALITY);

        /* ---- Background ---- */
        g2.setColor(BG_DARK);
        g2.fillRect(0, 0, getWidth(), getHeight());

        /* ---- Grid ---- */
        g2.setColor(GRID_COLOR);
        g2.setStroke(new BasicStroke(0.5f));
        for (int x = 0; x < getWidth();  x += 36) g2.drawLine(x, 0, x, getHeight());
        for (int y = 0; y < getHeight(); y += 36) g2.drawLine(0, y, getWidth(), y);

        /* ---- Radial glow corner ---- */
        RadialGradientPaint corner = new RadialGradientPaint(
            new Point2D.Float(getWidth(), 0), getWidth() * 0.6f,
            new float[]{0f, 1f},
            new Color[]{new Color(130, 80, 255, 18), new Color(0, 0, 0, 0)}
        );
        g2.setPaint(corner);
        g2.fillRect(0, 0, getWidth(), getHeight());

        /* ---- Edges ---- */
        for (VisualEdge edge : edges) {
            VisualNode s = getNode(edge.sourceId);
            VisualNode d = getNode(edge.destId);
            if (s == null || d == null) continue;

            boolean isHovered = (edge.sourceId == hoverEdgeSource && edge.destId == hoverEdgeDest);
            drawEdge(g2, s, d, edge, isHovered);
        }

        /* ---- Nodes ---- */
        for (VisualNode node : nodes) {
            drawNode(g2, node);
        }

        /* ---- Hover tooltip ---- */
        if (!hoverText.isEmpty()) {
            drawTooltip(g2, hoverText, tooltipX, tooltipY);
        }

        /* ---- Legend ---- */
        drawLegend(g2);

        g2.dispose();
    }

    /* -------- DRAW EDGE -------- */
    private void drawEdge(Graphics2D g2, VisualNode s, VisualNode d, VisualEdge edge, boolean hovered) {
        float[] dash = {6f, 5f};
        if (hovered) {
            /* Glow line */
            g2.setColor(new Color(255, 195, 60, 40));
            g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(s.x, s.y, d.x, d.y);
            g2.setColor(EDGE_HOVER);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        } else {
            g2.setColor(EDGE_COLOR);
            g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
                    10f, dash, 0f));
        }
        g2.drawLine(s.x, s.y, d.x, d.y);

        /* Arrowhead */
        drawArrow(g2, s.x, s.y, d.x, d.y, hovered);
    }

    /* -------- ARROWHEAD -------- */
    private void drawArrow(Graphics2D g2, int x1, int y1, int x2, int y2, boolean hovered) {
        double angle = Math.atan2(y2 - y1, x2 - x1);
        int nodeR = 22;
        int ax = (int)(x2 - nodeR * Math.cos(angle));
        int ay = (int)(y2 - nodeR * Math.sin(angle));

        double arrowAngle = Math.toRadians(25);
        int arrowLen = 10;

        int[] xPts = {
            ax,
            (int)(ax - arrowLen * Math.cos(angle - arrowAngle)),
            (int)(ax - arrowLen * Math.cos(angle + arrowAngle))
        };
        int[] yPts = {
            ay,
            (int)(ay - arrowLen * Math.sin(angle - arrowAngle)),
            (int)(ay - arrowLen * Math.sin(angle + arrowAngle))
        };

        g2.setStroke(new BasicStroke(1f));
        g2.setColor(hovered ? EDGE_HOVER : new Color(0, 210, 255, 100));
        g2.fillPolygon(xPts, yPts, 3);
    }

    /* -------- DRAW NODE -------- */
    private void drawNode(Graphics2D g2, VisualNode node) {
        int r = 22;
        Color typeColor = ACCENT_CYAN;

        /* Outer glow */
        for (int i = 3; i >= 1; i--) {
            g2.setColor(new Color(typeColor.getRed(), typeColor.getGreen(), typeColor.getBlue(),
                                  12 * i));
            g2.fillOval(node.x - r - i*4, node.y - r - i*4,
                        (r + i*4)*2, (r + i*4)*2);
        }

        /* Fill */
        g2.setColor(NODE_FILL);
        g2.fillOval(node.x - r, node.y - r, r*2, r*2);

        /* Border ring */
        g2.setColor(new Color(typeColor.getRed(), typeColor.getGreen(), typeColor.getBlue(), 200));
        g2.setStroke(new BasicStroke(1.8f));
        g2.drawOval(node.x - r, node.y - r, r*2, r*2);

        /* Inner dot */
        g2.setColor(new Color(typeColor.getRed(), typeColor.getGreen(), typeColor.getBlue(), 120));
        g2.fillOval(node.x - 5, node.y - 5, 10, 10);

        /* Node initial letter */
        g2.setColor(typeColor);
        g2.setFont(new Font("SansSerif", Font.BOLD, 13));
        String initial = node.name.length() > 0 ? String.valueOf(node.name.charAt(0)).toUpperCase() : "?";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(initial,
                node.x - fm.stringWidth(initial)/2,
                node.y + fm.getAscent()/2 - 2);

        /* Name label below */
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        g2.setColor(TEXT_PRIMARY);
        fm = g2.getFontMetrics();
        String label = node.name;
        g2.drawString(label, node.x - fm.stringWidth(label)/2, node.y + r + 16);

    }

    /* -------- TOOLTIP -------- */
    private void drawTooltip(Graphics2D g2, String text, int x, int y) {
        g2.setFont(new Font("SansSerif", Font.BOLD, 11));
        FontMetrics fm = g2.getFontMetrics();
        int tw = fm.stringWidth(text) + 24;
        int th = fm.getHeight() + 14;

        /* Clamp to panel bounds */
        int tx = Math.min(x + 14, getWidth()  - tw - 6);
        int ty = Math.max(y - th - 6, 6);

        /* Background */
        g2.setColor(new Color(22, 28, 48, 230));
        g2.fillRoundRect(tx, ty, tw, th, 8, 8);

        /* Border */
        g2.setColor(new Color(255, 195, 60, 160));
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(tx, ty, tw, th, 8, 8);

        /* Text */
        g2.setColor(ACCENT_GOLD);
        g2.drawString(text, tx + 12, ty + th - 8);
    }

    /* -------- LEGEND -------- */
    private void drawLegend(Graphics2D g2) {
        int lx = 14, ly = 14;
        int rowH = 20, dotR = 5, pad = 10;

        /* Background */
        int legendW = 110, legendH = TYPE_COLORS.size() * rowH + pad * 2;
        g2.setColor(new Color(16, 20, 35, 200));
        g2.fillRoundRect(lx, ly, legendW, legendH, 10, 10);
        g2.setColor(BORDER_DIM());
        g2.setStroke(new BasicStroke(1f));
        g2.drawRoundRect(lx, ly, legendW, legendH, 10, 10);

        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        int i = 0;
        for (Map.Entry<String, Color> entry : TYPE_COLORS.entrySet()) {
            int ey = ly + pad + i * rowH + rowH/2;
            g2.setColor(entry.getValue());
            g2.fillOval(lx + pad, ey - dotR, dotR*2, dotR*2);
            g2.setColor(TEXT_MUTED);
            g2.drawString(entry.getKey(), lx + pad + dotR*2 + 8, ey + 4);
            i++;
        }
    }

    private Color BORDER_DIM() { return new Color(0, 210, 255, 35); }

    /* -------- HELPERS -------- */

    private VisualNode getNode(int id) {
        for (VisualNode n : nodes) {
            if (n.id == id) return n;
        }
        return null;
    }

    /* -------- MOUSE EVENTS -------- */
    public void mouseMoved(MouseEvent e) {

        hoverText = "";
        hoverEdgeSource = -1;
        hoverEdgeDest   = -1;

        for (VisualEdge edge : edges) {

            VisualNode s = getNode(edge.sourceId);
            VisualNode d = getNode(edge.destId);

            if (s == null || d == null) continue;

            int mx = (s.x + d.x) / 2;
            int my = (s.y + d.y) / 2;

            if (Math.abs(e.getX() - mx) < 15 && Math.abs(e.getY() - my) < 15) {

                hoverText = "Cost: " + edge.cost + " | Time: " + edge.time;
                hoverEdgeSource = edge.sourceId;
                hoverEdgeDest   = edge.destId;
                tooltipX = e.getX();
                tooltipY = e.getY();
                break;
            }
        }

        repaint();
    }

    public void mouseDragged(MouseEvent e) {}
}