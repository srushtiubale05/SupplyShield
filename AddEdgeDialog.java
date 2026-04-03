package uri;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.List;

import database.NodeDAO;
import database.EdgeDAO;

public class AddEdgeDialog extends JDialog {

    JComboBox<String> sourceBox;
    JComboBox<String> destBox;

    JTextField costField;
    JTextField timeField;

    JButton saveBtn;

    NodeDAO nodeDAO = new NodeDAO();

    /* -------- PALETTE -------- */
    private static final Color BG_DARK      = new Color(10, 12, 20);
    private static final Color BG_CARD      = new Color(22, 28, 48);
    private static final Color BG_INPUT     = new Color(13, 17, 30);
    private static final Color ACCENT_CYAN  = new Color(0, 210, 255);
    private static final Color ACCENT_VIOLET= new Color(130, 80, 255);
    private static final Color ACCENT_GOLD  = new Color(255, 195, 60);
    private static final Color TEXT_PRIMARY = new Color(220, 230, 255);
    private static final Color TEXT_MUTED   = new Color(100, 120, 165);
    private static final Color BORDER_DIM   = new Color(0, 210, 255, 40);
    private static final Color BORDER_LIT   = new Color(0, 210, 255, 160);

    public AddEdgeDialog() {

        setTitle("Add Connection");
        setSize(420, 500);
        setMinimumSize(new Dimension(380, 460));
        setResizable(true);
        setLocationRelativeTo(null);
        setModal(true);

        /* -------- ROOT -------- */
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(0, 210, 255, 7));
                g2.setStroke(new BasicStroke(0.5f));
                for (int x = 0; x < getWidth();  x += 32) g2.drawLine(x, 0, x, getHeight());
                for (int y = 0; y < getHeight(); y += 32) g2.drawLine(0, y, getWidth(), y);
                RadialGradientPaint glow = new RadialGradientPaint(
                    new Point2D.Float(getWidth(), getHeight()),
                    getWidth() * 0.8f,
                    new float[]{0f, 1f},
                    new Color[]{new Color(130, 80, 255, 22), new Color(0, 0, 0, 0)}
                );
                g2.setPaint(glow);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        root.setBackground(BG_DARK);
        root.setOpaque(true);
        setContentPane(root);

        /* -------- HEADER -------- */
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 14));
        header.setOpaque(false);
        header.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_DIM));

        JLabel icon = new JLabel("⟷");
        icon.setFont(new Font("SansSerif", Font.BOLD, 20));
        icon.setForeground(ACCENT_VIOLET);

        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Add Connection");
        title.setFont(new Font("Serif", Font.BOLD, 16));
        title.setForeground(TEXT_PRIMARY);

        JLabel sub = new JLabel("SUPPLY NETWORK EDGE");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 9));
        sub.setForeground(ACCENT_VIOLET);

        titleStack.add(title);
        titleStack.add(sub);

        header.add(icon);
        header.add(titleStack);
        root.add(header, BorderLayout.NORTH);

        /* -------- FORM -------- */
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBorder(BorderFactory.createEmptyBorder(18, 22, 10, 22));

        /* ---- Route card (Source → Destination) ---- */
        JPanel routeCard = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(22, 28, 48));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(new Color(130, 80, 255, 60));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        routeCard.setOpaque(false);
        routeCard.setLayout(new BoxLayout(routeCard, BoxLayout.Y_AXIS));
        routeCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        routeCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        routeCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        /* Source */
        routeCard.add(makeLabel("SOURCE NODE"));
        routeCard.add(Box.createVerticalStrut(5));
        sourceBox = new JComboBox<>();
        styleComboBox(sourceBox, ACCENT_VIOLET);
        routeCard.add(sourceBox);

        /* Arrow divider */
        JPanel arrowRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 6));
        arrowRow.setOpaque(false);
        arrowRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel arrow = new JLabel("↓");
        arrow.setFont(new Font("SansSerif", Font.BOLD, 16));
        arrow.setForeground(new Color(130, 80, 255, 140));
        arrowRow.add(arrow);
        routeCard.add(arrowRow);

        /* Destination */
        routeCard.add(makeLabel("DESTINATION NODE"));
        routeCard.add(Box.createVerticalStrut(5));
        destBox = new JComboBox<>();
        styleComboBox(destBox, ACCENT_VIOLET);
        routeCard.add(destBox);

        form.add(routeCard);
        form.add(Box.createVerticalStrut(18));

        /* ---- Metrics card (Cost + Time side-by-side) ---- */
        JPanel metricsCard = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(22, 28, 48));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(new Color(255, 195, 60, 50));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        metricsCard.setOpaque(false);
        metricsCard.setLayout(new GridLayout(1, 2, 14, 0));
        metricsCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        metricsCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        metricsCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        /* Cost */
        JPanel costCol = new JPanel();
        costCol.setOpaque(false);
        costCol.setLayout(new BoxLayout(costCol, BoxLayout.Y_AXIS));
        costCol.add(makeLabel("COST  ($)"));
        costCol.add(Box.createVerticalStrut(5));
        costField = makeTextField("0.00", ACCENT_GOLD);
        costCol.add(costField);
        metricsCard.add(costCol);

        /* Time */
        JPanel timeCol = new JPanel();
        timeCol.setOpaque(false);
        timeCol.setLayout(new BoxLayout(timeCol, BoxLayout.Y_AXIS));
        timeCol.add(makeLabel("TIME  (days)"));
        timeCol.add(Box.createVerticalStrut(5));
        timeField = makeTextField("0", ACCENT_GOLD);
        timeCol.add(timeField);
        metricsCard.add(timeCol);

        form.add(metricsCard);
        form.add(Box.createVerticalStrut(10));

        /* ---- Scroll wrapper ---- */
        JScrollPane formScroll = new JScrollPane(form,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        styleScrollBar(formScroll.getVerticalScrollBar());
        root.add(formScroll, BorderLayout.CENTER);

        /* -------- SAVE BUTTON -------- */
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 12));
        btnRow.setOpaque(false);
        btnRow.setBorder(new MatteBorder(1, 0, 0, 0, BORDER_DIM));

        saveBtn = buildSaveButton();
        btnRow.add(saveBtn);
        root.add(btnRow, BorderLayout.SOUTH);

        /* -------- WIRE UP -------- */
        saveBtn.addActionListener(e -> saveConnection());
        loadNodes();

        setVisible(true);
    }

    /* -------- SAVE BUTTON -------- */
    private JButton buildSaveButton() {
        JButton btn = new JButton("Save Connection") {
            private float glow = 0f;
            private Timer t;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { animate(true); }
                    public void mouseExited(MouseEvent e)  { animate(false); }
                });
            }
            void animate(boolean in) {
                if (t != null) t.stop();
                t = new Timer(16, null);
                t.addActionListener(ev -> {
                    glow = in ? Math.min(1f, glow + 0.1f) : Math.max(0f, glow - 0.08f);
                    repaint();
                    if ((in && glow >= 1f) || (!in && glow <= 0f)) t.stop();
                });
                t.start();
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                if (glow > 0) {
                    g2.setColor(new Color(130, 80, 255, (int)(35 * glow)));
                    g2.fillRoundRect(0, 0, w, h, 10, 10);
                }
                Color base = TEXT_MUTED, accent = ACCENT_VIOLET;
                g2.setColor(new Color(
                    (int)(base.getRed()   + (accent.getRed()   - base.getRed())   * glow),
                    (int)(base.getGreen() + (accent.getGreen() - base.getGreen()) * glow),
                    (int)(base.getBlue()  + (accent.getBlue()  - base.getBlue())  * glow)
                ));
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(1, 1, w-2, h-2, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setForeground(new Color(140, 110, 220));
        btn.setBackground(new Color(0,0,0,0));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 22, 8, 22));
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setForeground(ACCENT_VIOLET); }
            public void mouseExited(MouseEvent e)  { btn.setForeground(new Color(140, 110, 220)); }
        });
        return btn;
    }

    /* -------- SCROLLBAR -------- */
    private void styleScrollBar(JScrollBar sb) {
        sb.setBackground(BG_DARK);
        sb.setPreferredSize(new Dimension(6, 0));
        sb.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = new Color(130, 80, 255, 100);
                trackColor = BG_DARK;
            }
            @Override protected JButton createDecreaseButton(int o) { return zero(); }
            @Override protected JButton createIncreaseButton(int o) { return zero(); }
            private JButton zero() {
                JButton b = new JButton(); b.setPreferredSize(new Dimension(0,0)); return b;
            }
            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(thumbColor);
                g2.fillRoundRect(r.x+1, r.y+2, r.width-2, r.height-4, 6, 6);
                g2.dispose();
            }
        });
    }

    /* -------- LABEL FACTORY -------- */
    private JLabel makeLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 9));
        lbl.setForeground(TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    /* -------- TEXT FIELD FACTORY -------- */
    private JTextField makeTextField(String placeholder, Color focusAccent) {
        JTextField tf = new JTextField() {
            private boolean focused = false;
            {
                addFocusListener(new FocusAdapter() {
                    public void focusGained(FocusEvent e) { focused = true;  repaint(); }
                    public void focusLost(FocusEvent e)   { focused = false; repaint(); }
                });
            }
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color border = focused
                    ? new Color(focusAccent.getRed(), focusAccent.getGreen(), focusAccent.getBlue(), 200)
                    : BORDER_DIM;
                g2.setColor(border);
                g2.setStroke(new BasicStroke(focused ? 1.5f : 1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 8, 8);
                g2.dispose();
            }
        };
        tf.setText(placeholder);
        tf.setBackground(BG_INPUT);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(focusAccent);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        tf.setOpaque(true);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);

        /* Clear placeholder on first focus */
        tf.addFocusListener(new FocusAdapter() {
            boolean cleared = false;
            public void focusGained(FocusEvent e) {
                if (!cleared) { tf.setText(""); cleared = true; }
            }
        });
        return tf;
    }

    /* -------- COMBO BOX STYLING -------- */
    private void styleComboBox(JComboBox<String> cb, Color accent) {
        cb.setBackground(BG_INPUT);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(new Font("SansSerif", Font.PLAIN, 13));
        cb.setBorder(BorderFactory.createLineBorder(BORDER_DIM, 1));
        cb.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cb.setAlignmentX(Component.LEFT_ALIGNMENT);
        cb.setUI(new BasicComboBoxUI() {
            @Override protected JButton createArrowButton() {
                JButton b = new JButton("⌄") {
                    @Override protected void paintComponent(Graphics g) {
                        g.setColor(BG_INPUT);
                        g.fillRect(0, 0, getWidth(), getHeight());
                        g.setColor(accent);
                        g.setFont(new Font("SansSerif", Font.BOLD, 12));
                        FontMetrics fm = g.getFontMetrics();
                        String s = "⌄";
                        g.drawString(s, (getWidth()-fm.stringWidth(s))/2,
                                       (getHeight()+fm.getAscent())/2 - 2);
                    }
                };
                b.setBorder(BorderFactory.createEmptyBorder());
                b.setBackground(BG_INPUT);
                return b;
            }
            @Override public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(BG_INPUT);
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
        });
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(
                    JList<?> list, Object val, int idx, boolean sel, boolean focus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, val, idx, sel, focus);
                lbl.setBackground(sel ? new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 40) : BG_INPUT);
                lbl.setForeground(sel ? accent : TEXT_PRIMARY);
                lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
                lbl.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
                return lbl;
            }
        });
    }

    /* -------- LOAD NODES (unchanged logic) -------- */
    private void loadNodes() {

        List<String> nodes = nodeDAO.getAllNodes();

        for (String node : nodes) {
            sourceBox.addItem(node);
            destBox.addItem(node);
        }
    }

    /* -------- SAVE CONNECTION (unchanged logic) -------- */
    private void saveConnection() {

        try {

            String sourceText = (String) sourceBox.getSelectedItem();
            String destText   = (String) destBox.getSelectedItem();

            int source      = Integer.parseInt(sourceText.split("-")[0]);
            int destination = Integer.parseInt(destText.split("-")[0]);

            double cost = Double.parseDouble(costField.getText());
            int    time = Integer.parseInt(timeField.getText());

            EdgeDAO dao = new EdgeDAO();
            dao.insertEdge(source, destination, cost, time);

            UIManager.put("OptionPane.background",        BG_CARD);
            UIManager.put("Panel.background",             BG_CARD);
            UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
            UIManager.put("Button.background",            BG_INPUT);
            UIManager.put("Button.foreground",            ACCENT_VIOLET);
            JOptionPane.showMessageDialog(this, "Connection Saved", "Success",
                    JOptionPane.INFORMATION_MESSAGE);

            dispose();

        } catch (Exception e) {

            UIManager.put("OptionPane.background",        BG_CARD);
            UIManager.put("Panel.background",             BG_CARD);
            UIManager.put("OptionPane.messageForeground", new Color(255, 90, 90));
            UIManager.put("Button.background",            BG_INPUT);
            UIManager.put("Button.foreground",            ACCENT_VIOLET);
            JOptionPane.showMessageDialog(this, "Error saving connection", "Error",
                    JOptionPane.ERROR_MESSAGE);

            e.printStackTrace();
        }
    }
}