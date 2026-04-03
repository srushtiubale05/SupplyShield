package uri;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

import database.NodeDAO;
import graph.Node;

public class AddNodeDialog extends JDialog {

    JTextField nameField;
    JTextField locationField;
    JComboBox<String> typeBox;

    JButton saveBtn;

    /* -------- PALETTE (matches NetworkBuilderUI) -------- */
    private static final Color BG_DARK     = new Color(10, 12, 20);
    private static final Color BG_CARD     = new Color(22, 28, 48);
    private static final Color BG_INPUT    = new Color(13, 17, 30);
    private static final Color ACCENT_CYAN = new Color(0, 210, 255);
    private static final Color ACCENT_VIOLET = new Color(130, 80, 255);
    private static final Color TEXT_PRIMARY = new Color(220, 230, 255);
    private static final Color TEXT_MUTED  = new Color(100, 120, 165);
    private static final Color BORDER_DIM  = new Color(0, 210, 255, 40);
    private static final Color BORDER_LIT  = new Color(0, 210, 255, 160);

    public AddNodeDialog() {

        setTitle("Add Node");
        setSize(400, 420);
        setResizable(true);
        setMinimumSize(new Dimension(360, 400));
        setLocationRelativeTo(null);
        setModal(true);
        setUndecorated(false);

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
                    new Color[]{new Color(130, 80, 255, 22), new Color(0,0,0,0)}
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

        JLabel icon = new JLabel("⬡");
        icon.setFont(new Font("SansSerif", Font.PLAIN, 18));
        icon.setForeground(ACCENT_CYAN);

        JPanel titleStack = new JPanel();
        titleStack.setOpaque(false);
        titleStack.setLayout(new BoxLayout(titleStack, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Add Node");
        title.setFont(new Font("Serif", Font.BOLD, 16));
        title.setForeground(TEXT_PRIMARY);

        JLabel sub = new JLabel("SUPPLY NETWORK");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 9));
        sub.setForeground(ACCENT_CYAN);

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

        /* Name */
        form.add(makeLabel("NAME"));
        form.add(Box.createVerticalStrut(5));
        nameField = makeTextField();
        form.add(nameField);
        form.add(Box.createVerticalStrut(14));

        /* Type */
        form.add(makeLabel("NODE TYPE"));
        form.add(Box.createVerticalStrut(5));
        typeBox = new JComboBox<>(new String[]{"Supplier", "Factory", "Warehouse", "Retailer"});
        styleComboBox(typeBox);
        form.add(typeBox);
        form.add(Box.createVerticalStrut(14));

        /* Location */
        form.add(makeLabel("LOCATION"));
        form.add(Box.createVerticalStrut(5));
        locationField = makeTextField();
        form.add(locationField);
        form.add(Box.createVerticalStrut(10)); // bottom breathing room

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

        saveBtn = new JButton("Save Node") {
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
                    g2.setColor(new Color(0, 210, 255, (int)(35 * glow)));
                    g2.fillRoundRect(0, 0, w, h, 10, 10);
                }
                g2.setColor(new Color(
                    (int)(TEXT_MUTED.getRed()   + (ACCENT_CYAN.getRed()   - TEXT_MUTED.getRed())   * glow),
                    (int)(TEXT_MUTED.getGreen() + (ACCENT_CYAN.getGreen() - TEXT_MUTED.getGreen()) * glow),
                    (int)(TEXT_MUTED.getBlue()  + (ACCENT_CYAN.getBlue()  - TEXT_MUTED.getBlue())  * glow)
                ));
                g2.setStroke(new BasicStroke(1.4f));
                g2.drawRoundRect(1, 1, w - 2, h - 2, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        saveBtn.setForeground(new Color(100, 190, 220));
        saveBtn.setBackground(new Color(0, 0, 0, 0));
        saveBtn.setOpaque(false);
        saveBtn.setContentAreaFilled(false);
        saveBtn.setBorderPainted(false);
        saveBtn.setFocusPainted(false);
        saveBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        saveBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        saveBtn.setBorder(BorderFactory.createEmptyBorder(8, 22, 8, 22));
        saveBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { saveBtn.setForeground(ACCENT_CYAN); }
            public void mouseExited(MouseEvent e)  { saveBtn.setForeground(new Color(100, 190, 220)); }
        });

        btnRow.add(saveBtn);
        root.add(btnRow, BorderLayout.SOUTH);

        /* -------- BUTTON ACTIONS -------- */
        saveBtn.addActionListener(e -> saveNode());

        setVisible(true);
    }

    /* -------- SCROLLBAR STYLING -------- */
    private void styleScrollBar(JScrollBar sb) {
        sb.setBackground(BG_DARK);
        sb.setPreferredSize(new Dimension(6, 0));
        sb.setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = new Color(0, 210, 255, 80);
                trackColor = BG_DARK;
            }
            @Override protected JButton createDecreaseButton(int o) { return zero(); }
            @Override protected JButton createIncreaseButton(int o) { return zero(); }
            private JButton zero() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }
            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(thumbColor);
                g2.fillRoundRect(r.x + 1, r.y + 2, r.width - 2, r.height - 4, 6, 6);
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
    private JTextField makeTextField() {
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
                g2.setColor(focused ? BORDER_LIT : BORDER_DIM);
                g2.setStroke(new BasicStroke(focused ? 1.5f : 1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
            }
        };
        tf.setBackground(BG_INPUT);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(ACCENT_CYAN);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        tf.setOpaque(true);
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        tf.setAlignmentX(Component.LEFT_ALIGNMENT);
        return tf;
    }

    /* -------- COMBO BOX STYLING -------- */
    private void styleComboBox(JComboBox<String> cb) {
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
                        g.setColor(ACCENT_CYAN);
                        g.setFont(new Font("SansSerif", Font.BOLD, 12));
                        FontMetrics fm = g.getFontMetrics();
                        String s = "⌄";
                        g.drawString(s, (getWidth() - fm.stringWidth(s)) / 2,
                                       (getHeight() + fm.getAscent()) / 2 - 2);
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
                lbl.setBackground(sel ? new Color(0, 210, 255, 40) : BG_INPUT);
                lbl.setForeground(sel ? ACCENT_CYAN : TEXT_PRIMARY);
                lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
                lbl.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
                return lbl;
            }
        });

        /* Style the popup */
        Object popup = cb.getAccessibleContext();
        cb.addPopupMenuListener(new javax.swing.event.PopupMenuListener() {
            public void popupMenuWillBecomeVisible(javax.swing.event.PopupMenuEvent e) {
                JScrollPane sp = findScrollPane(cb);
                if (sp != null) {
                    sp.setBorder(BorderFactory.createLineBorder(BORDER_LIT, 1));
                    sp.getViewport().setBackground(BG_INPUT);
                }
            }
            public void popupMenuWillBecomeInvisible(javax.swing.event.PopupMenuEvent e) {}
            public void popupMenuCanceled(javax.swing.event.PopupMenuEvent e) {}
        });
    }

    private JScrollPane findScrollPane(JComboBox<?> cb) {
        for (int i = 0; i < cb.getUI().getAccessibleChildrenCount(cb); i++) {
            Object child = cb.getUI().getAccessibleChild(cb, i);
            if (child instanceof JPopupMenu) {
                JPopupMenu pop = (JPopupMenu) child;
                for (Component c : pop.getComponents())
                    if (c instanceof JScrollPane) return (JScrollPane) c;
            }
        }
        return null;
    }

    /* -------- SAVE NODE (unchanged logic) -------- */
    private void saveNode() {

        String name     = nameField.getText();
        String type     = (String) typeBox.getSelectedItem();
        String location = locationField.getText();

        Node node = new Node(0, name, type, location);

        NodeDAO dao = new NodeDAO();
        dao.insertNode(node);

        /* Styled confirm dialog */
        UIManager.put("OptionPane.background",         BG_CARD);
        UIManager.put("Panel.background",              BG_CARD);
        UIManager.put("OptionPane.messageForeground",  TEXT_PRIMARY);
        UIManager.put("Button.background",             BG_INPUT);
        UIManager.put("Button.foreground",             ACCENT_CYAN);
        JOptionPane.showMessageDialog(this, "Node Saved", "Success",
                JOptionPane.INFORMATION_MESSAGE);

        dispose();
    }
}