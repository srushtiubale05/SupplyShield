package uri;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;

import database.NodeDAO;
import database.EdgeDAO;

public class NetworkBuilderUI extends JFrame {

    JButton addNodeBtn;
    JButton addEdgeBtn;
    JButton viewNetworkBtn;

    JTextArea displayArea;

    /* -------- PALETTE -------- */
    private static final Color BG_DARK        = new Color(10, 12, 20);
    private static final Color BG_PANEL       = new Color(16, 20, 35);
    private static final Color BG_CARD        = new Color(22, 28, 48);
    private static final Color ACCENT_CYAN    = new Color(0, 210, 255);
    private static final Color ACCENT_VIOLET  = new Color(130, 80, 255);
    private static final Color ACCENT_GOLD    = new Color(255, 195, 60);
    private static final Color TEXT_PRIMARY   = new Color(220, 230, 255);
    private static final Color TEXT_MUTED     = new Color(100, 120, 165);
    private static final Color BORDER_GLOW    = new Color(0, 210, 255, 60);

    public NetworkBuilderUI() {

        setTitle("SupplyShield — Network Builder");
        setSize(820, 580);
        setMinimumSize(new Dimension(680, 460));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setUndecorated(false);

        /* -------- CONTENT PANE -------- */
        JPanel root = new GlassPane();
        root.setLayout(new BorderLayout(0, 0));
        setContentPane(root);

        /* -------- TOP PANEL -------- */
        JPanel topPanel = buildTopPanel();
        root.add(topPanel, BorderLayout.NORTH);

        /* -------- DISPLAY AREA -------- */
        displayArea = new JTextArea();
        displayArea.setEditable(false);
        displayArea.setBackground(new Color(13, 17, 30));
        displayArea.setForeground(TEXT_PRIMARY);
        displayArea.setCaretColor(ACCENT_CYAN);
        displayArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        displayArea.setLineWrap(true);
        displayArea.setWrapStyleWord(true);
        displayArea.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        displayArea.setText("  Network data will appear here...");
        displayArea.setForeground(TEXT_MUTED);

        JScrollPane scrollPane = new JScrollPane(displayArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setBackground(BG_DARK);
        scrollPane.getViewport().setBackground(new Color(13, 17, 30));
        styleScrollBar(scrollPane.getVerticalScrollBar());
        styleScrollBar(scrollPane.getHorizontalScrollBar());

        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setOpaque(false);
        centerWrap.setBorder(BorderFactory.createEmptyBorder(0, 20, 20, 20));

        JPanel cardPanel = new RoundedPanel(14, BG_CARD, BORDER_GLOW);
        cardPanel.setLayout(new BorderLayout());

        JPanel cardHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        cardHeader.setOpaque(false);
        cardHeader.setBorder(new MatteBorder(0, 0, 1, 0, new Color(0, 210, 255, 30)));

        JLabel outputLabel = new JLabel("● NETWORK OUTPUT");
        outputLabel.setFont(new Font("SansSerif", Font.BOLD, 10));
        outputLabel.setForeground(ACCENT_CYAN);
//        outputLabel.setLetterSpacing(3);
        cardHeader.add(outputLabel);

        cardPanel.add(cardHeader, BorderLayout.NORTH);
        cardPanel.add(scrollPane, BorderLayout.CENTER);

        centerWrap.add(cardPanel, BorderLayout.CENTER);
        root.add(centerWrap, BorderLayout.CENTER);

        /* -------- STATUS BAR -------- */
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 6));
        statusBar.setBackground(new Color(8, 10, 18));
        statusBar.setBorder(new MatteBorder(1, 0, 0, 0, new Color(0, 210, 255, 25)));

        JLabel statusDot = new JLabel("◉");
        statusDot.setForeground(new Color(80, 255, 160));
        statusDot.setFont(new Font("SansSerif", Font.PLAIN, 11));

        JLabel statusText = new JLabel("System Ready");
        statusText.setForeground(TEXT_MUTED);
        statusText.setFont(new Font("SansSerif", Font.PLAIN, 11));

        statusBar.add(statusDot);
        statusBar.add(statusText);
        root.add(statusBar, BorderLayout.SOUTH);

        /* -------- BUTTON ACTIONS -------- */
        addNodeBtn.addActionListener(e -> {
            new AddNodeDialog();
        });

        addEdgeBtn.addActionListener(e -> {
            new AddEdgeDialog();
        });

//        viewNetworkBtn.addActionListener(e -> showNetwork());
        viewNetworkBtn.addActionListener(e -> {

            NodeDAO nodeDAO = new NodeDAO();
            EdgeDAO edgeDAO = new EdgeDAO();

            GraphPanel panel = new GraphPanel();

            panel.setData(
                nodeDAO.getVisualNodes(),
                edgeDAO.getVisualEdges()
            );

            JFrame frame = new JFrame("Supply Chain Graph");
            frame.add(panel);
            frame.setSize(800,500);
            frame.setVisible(true);
        });

        /* -------- SHOW WINDOW -------- */
        setVisible(true);
        
    }

    /* -------- BUILD TOP PANEL -------- */
    private JPanel buildTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(BG_PANEL);
        topPanel.setBorder(new MatteBorder(0, 0, 1, 0, new Color(0, 210, 255, 40)));

        /* Brand */
        JPanel brandArea = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 14));
        brandArea.setOpaque(false);

        JLabel shield = new JLabel("⬡");
        shield.setFont(new Font("SansSerif", Font.PLAIN, 22));
        shield.setForeground(ACCENT_CYAN);

        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("SupplyShield");
        title.setFont(new Font("Serif", Font.BOLD, 18));
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("NETWORK BUILDER");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 9));
        subtitle.setForeground(ACCENT_CYAN);

        titleStack.add(title);
        titleStack.add(subtitle);

        brandArea.add(shield);
        brandArea.add(titleStack);
        topPanel.add(brandArea, BorderLayout.WEST);

        /* Buttons */
        JPanel btnArea = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        btnArea.setOpaque(false);

        addNodeBtn     = makeFancyButton("＋  Add Node",       ACCENT_CYAN,   BG_DARK);
        addEdgeBtn     = makeFancyButton("⟷  Add Connection",  ACCENT_VIOLET, BG_DARK);
        viewNetworkBtn = makeFancyButton("◎  View Network",    ACCENT_GOLD,   BG_DARK);

        btnArea.add(addNodeBtn);
        btnArea.add(addEdgeBtn);
        btnArea.add(viewNetworkBtn);
        topPanel.add(btnArea, BorderLayout.EAST);

        return topPanel;
    }

    /* -------- FANCY BUTTON FACTORY -------- */
    private JButton makeFancyButton(String text, Color accent, Color bg) {
        JButton btn = new JButton(text) {
            private float glowAlpha = 0f;
            private Timer timer;

            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { animateGlow(true); }
                    public void mouseExited(MouseEvent e)  { animateGlow(false); }
                });
            }

            private void animateGlow(boolean in) {
                if (timer != null) timer.stop();
                timer = new Timer(16, null);
                timer.addActionListener(ev -> {
                    glowAlpha = in ? Math.min(1f, glowAlpha + 0.1f)
                                   : Math.max(0f, glowAlpha - 0.08f);
                    repaint();
                    if ((in && glowAlpha >= 1f) || (!in && glowAlpha <= 0f)) timer.stop();
                });
                timer.start();
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth(), h = getHeight();
                RoundRectangle2D rr = new RoundRectangle2D.Float(1, 1, w - 2, h - 2, 10, 10);

                /* Glow fill on hover */
                if (glowAlpha > 0) {
                    Color glowFill = new Color(accent.getRed(), accent.getGreen(), accent.getBlue(),
                                               (int)(30 * glowAlpha));
                    g2.setColor(glowFill);
                    g2.fill(rr);
                }

                /* Border */
                g2.setStroke(new BasicStroke(1.4f));
                Color border = new Color(
                    (int)(TEXT_MUTED.getRed()   + (accent.getRed()   - TEXT_MUTED.getRed())   * glowAlpha),
                    (int)(TEXT_MUTED.getGreen() + (accent.getGreen() - TEXT_MUTED.getGreen()) * glowAlpha),
                    (int)(TEXT_MUTED.getBlue()  + (accent.getBlue()  - TEXT_MUTED.getBlue())  * glowAlpha)
                );
                g2.setColor(border);
                g2.draw(rr);

                g2.dispose();
                super.paintComponent(g);
            }
        };

        btn.setForeground(new Color(
            (int)(TEXT_MUTED.getRed()   * 0.4 + accent.getRed()   * 0.6),
            (int)(TEXT_MUTED.getGreen() * 0.4 + accent.getGreen() * 0.6),
            (int)(TEXT_MUTED.getBlue()  * 0.4 + accent.getBlue()  * 0.6)
        ));
        btn.setBackground(new Color(0, 0, 0, 0));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setForeground(accent); }
            public void mouseExited(MouseEvent e)  {
                btn.setForeground(new Color(
                    (int)(TEXT_MUTED.getRed()   * 0.4 + accent.getRed()   * 0.6),
                    (int)(TEXT_MUTED.getGreen() * 0.4 + accent.getGreen() * 0.6),
                    (int)(TEXT_MUTED.getBlue()  * 0.4 + accent.getBlue()  * 0.6)
                ));
            }
        });

        return btn;
    }

    /* -------- SCROLLBAR STYLING -------- */
    private void styleScrollBar(JScrollBar sb) {
        sb.setBackground(BG_DARK);
        sb.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = new Color(0, 210, 255, 80);
                trackColor = BG_DARK;
            }
            @Override protected JButton createDecreaseButton(int o) { return zeroBtn(); }
            @Override protected JButton createIncreaseButton(int o) { return zeroBtn(); }
            private JButton zeroBtn() {
                JButton b = new JButton(); b.setPreferredSize(new Dimension(0, 0)); return b;
            }
            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(thumbColor);
                g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6);
                g2.dispose();
            }
        });
    }

    /* -------- DISPLAY NETWORK -------- */
    private void showNetwork() {

        NodeDAO nodeDAO = new NodeDAO();
        EdgeDAO edgeDAO = new EdgeDAO();

        String nodes = nodeDAO.getAllNodesFormatted();
        String edges = edgeDAO.getAllEdgesFormatted();

        displayArea.setForeground(TEXT_PRIMARY);
        displayArea.setText(
                "===== NODES =====\n" +
                nodes +
                "\n===== CONNECTIONS =====\n" +
                edges
        );
    }

    /* ======================================================
       INNER CLASSES — Custom painted panels
       ====================================================== */

    /** Full-window dark background with subtle grid lines */
    static class GlassPane extends JPanel {
        GlassPane() { setOpaque(true); setBackground(BG_DARK); }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(new Color(0, 210, 255, 8));
            g2.setStroke(new BasicStroke(0.5f));
            int step = 36;
            for (int x = 0; x < getWidth();  x += step) g2.drawLine(x, 0, x, getHeight());
            for (int y = 0; y < getHeight(); y += step) g2.drawLine(0, y, getWidth(), y);

            /* Radial vignette-style accent glow in top-right */
            RadialGradientPaint vignette = new RadialGradientPaint(
                new Point2D.Float(getWidth(), 0),
                getWidth() * 0.75f,
                new float[]{0f, 1f},
                new Color[]{new Color(130, 80, 255, 18), new Color(0, 0, 0, 0)}
            );
            g2.setPaint(vignette);
            g2.fillRect(0, 0, getWidth(), getHeight());

            g2.dispose();
        }
    }

    /** Rounded card panel with glowing border */
    static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bg;
        private final Color border;

        RoundedPanel(int radius, Color bg, Color border) {
            this.radius = radius; this.bg = bg; this.border = border;
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.setColor(border);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}

/* -------- HELPER: letter-spacing label (approx via HTML) -------- */
class LetterSpacingLabel {}