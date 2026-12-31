package waste.ui;

import waste.controller.WasteController;
import waste.controller.WasteResult;
import waste.exception.InvalidWasteException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.util.Locale;

/**
 * Presentation layer only. All calculations remain in WasteController.
 * The moving crystal-like background is visual feedback, not business logic.
 */
public class WasteDashboard extends JPanel {
    private static final Color INK = new Color(235, 248, 249);
    private static final Color MUTED = new Color(171, 202, 207);
    private static final Color CYAN = new Color(122, 238, 222);
    private static final Color PURPLE = new Color(175, 142, 255);
    private static final Color GLASS = new Color(14, 21, 34, 232);
    private static final Color GLASS_LINE = new Color(225, 249, 255, 155);
    private static final Color GLASS_INNER = new Color(255, 255, 255, 28);
    private static final Color GLASS_SHADOW = new Color(0, 0, 0, 125);
    private static final Font FONT = new Font("SansSerif", Font.PLAIN, 14);
    private static final Font BOLD = new Font("SansSerif", Font.BOLD, 14);

    private final JTextField batch = new JTextField("101");
    private final JTextField weight = new JTextField("100");
    private final JComboBox<String> category = new JComboBox<>(
            new String[]{"BIODEGRADABLE", "RECYCLABLE", "ELECTRONIC"});
    private final JLabel status = new JLabel("SYSTEM READY  •  AWAITING BATCH");
    private final ResultCard result = new ResultCard();
    private float phase = 0;

    public WasteDashboard() {
        setLayout(new BorderLayout(0, 22));
        setBorder(new EmptyBorder(30, 38, 25, 38));
        setOpaque(false);

        Timer motion = new Timer(45, e -> {
            phase += 0.012f;
            repaint();
        });
        motion.start();

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = text("WASTE / CONTROL", 15, true, CYAN);
        JLabel project = text("SMART MATERIAL RECOVERY  /  JAVA", 12, true, MUTED);
        header.add(title, BorderLayout.WEST);
        header.add(project, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        GlassPanel input = new GlassPanel();
        input.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.insets = new Insets(10, 18, 10, 18);

        JLabel heading = text("Batch intake", 28, true, INK);
        addAt(input, heading, g, 0, 0, 2);
        addAt(input, text("Enter the batch details. The controller applies the category rule.", 13, false, MUTED), g, 1, 0, 2);
        addAt(input, text("BATCH ID", 11, true, MUTED), g, 2, 0, 1);
        addAt(input, text("TOTAL WEIGHT (KG)", 11, true, MUTED), g, 2, 1, 1);
        style(batch);
        style(weight);
        addAt(input, batch, g, 3, 0, 1);
        addAt(input, weight, g, 3, 1, 1);
        addAt(input, text("WASTE CATEGORY", 11, true, MUTED), g, 4, 0, 2);
        style(category);
        addAt(input, category, g, 5, 0, 2);
        JButton process = new GlassButton("PROCESS BATCH");
        process.addActionListener(e -> processBatch());
        addAt(input, process, g, 6, 0, 2);
        status.setFont(FONT);
        status.setForeground(CYAN);
        addAt(input, status, g, 7, 0, 2);
        addAt(input, text("Recovery rates: biodegradable 60%  •  recyclable 80%  •  electronic 40%", 11, false, MUTED), g, 8, 0, 2);

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.add(input, BorderLayout.NORTH);

        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);
        right.add(result, BorderLayout.CENTER);

        JPanel center = new JPanel(new GridLayout(1, 2, 22, 0));
        center.setOpaque(false);
        center.add(left);
        center.add(right);
        add(center, BorderLayout.CENTER);

        JLabel footer = text("S.K. VIKAT  /  1DB25CS139     +     PAVITHRA S  /  1DB25CS118", 11, true, MUTED);
        add(footer, BorderLayout.SOUTH);
    }

    private void processBatch() {
        try {
            WasteResult r = WasteController.process(
                    Integer.parseInt(batch.getText().trim()),
                    String.valueOf(category.getSelectedItem()),
                    Double.parseDouble(weight.getText().trim()));
            result.showResult(r);
            status.setText("BATCH PROCESSED  •  RESULT VERIFIED");
            status.setForeground(CYAN);
        } catch (InvalidWasteException e) {
            result.showError(e.getMessage());
            status.setText("BATCH REJECTED  •  INVALID INPUT");
            status.setForeground(new Color(255, 150, 157));
        } catch (NumberFormatException e) {
            result.showError("Enter a valid batch ID and weight.");
            status.setText("BATCH REJECTED  •  INVALID INPUT");
            status.setForeground(new Color(255, 150, 157));
        }
    }

    private static void addAt(JPanel panel, Component component, GridBagConstraints source, int row, int col, int span) {
        GridBagConstraints g = (GridBagConstraints) source.clone();
        g.gridx = col;
        g.gridy = row;
        g.gridwidth = span;
        panel.add(component, g);
    }

    private static JLabel text(String value, int size, boolean bold, Color color) {
        JLabel label = new JLabel(value);
        label.setFont(new Font("SansSerif", bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(color);
        return label;
    }

    private static void style(JComponent c) {
        c.setFont(FONT);
        c.setForeground(INK);
        c.setBackground(new Color(20, 31, 47));
        c.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(204, 247, 250, 115)),
                new EmptyBorder(11, 12, 11, 12)));
    }

    @Override
    protected void paintComponent(Graphics raw) {
        Graphics2D g = (Graphics2D) raw.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, new Color(7, 15, 31), getWidth(), getHeight(), new Color(34, 21, 65)));
        g.fillRect(0, 0, getWidth(), getHeight());
        float x = (float) (getWidth() * (0.18 + 0.08 * Math.sin(phase)));
        float y = (float) (getHeight() * (0.24 + 0.06 * Math.cos(phase)));
        g.setColor(new Color(77, 231, 215, 35));
        g.fill(new Ellipse2D.Float(x - 180, y - 180, 360, 360));
        x = (float) (getWidth() * (0.80 + 0.06 * Math.cos(phase * 0.8)));
        y = (float) (getHeight() * (0.75 + 0.07 * Math.sin(phase * 0.8)));
        g.setColor(new Color(169, 122, 255, 32));
        g.fill(new Ellipse2D.Float(x - 220, y - 220, 440, 440));
        g.dispose();
        super.paintComponent(raw);
    }

    public static void showWindow() {
        JFrame frame = new JFrame("Smart Waste Segregation System");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(new WasteDashboard());
        frame.setSize(1120, 720);
        frame.setMinimumSize(new Dimension(900, 620));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static class GlassPanel extends JPanel {
        GlassPanel() {
            setOpaque(false);
            setBorder(new EmptyBorder(18, 12, 18, 12));
        }

        @Override
        protected void paintComponent(Graphics raw) {
            Graphics2D g = (Graphics2D) raw.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(GLASS_SHADOW);
            g.fillRoundRect(7, 10, getWidth() - 1, getHeight() - 1, 26, 26);
            g.setPaint(new GradientPaint(0, 0, new Color(35, 56, 79, 245),
                    0, getHeight(), new Color(8, 14, 26, 240)));
            g.fillRoundRect(0, 0, getWidth() - 8, getHeight() - 8, 25, 25);
            g.setColor(GLASS_INNER);
            g.fillRoundRect(3, 3, getWidth() - 14, Math.min(82, getHeight() - 10), 22, 22);
            g.setColor(GLASS_LINE);
            g.drawRoundRect(0, 0, getWidth() - 9, getHeight() - 9, 25, 25);
            g.setColor(new Color(255, 255, 255, 82));
            g.drawLine(24, 2, Math.max(24, getWidth() - 34), 2);
            g.dispose();
            super.paintComponent(raw);
        }
    }

    private static class GlassButton extends JButton {
        GlassButton(String label) {
            super(label);
            setFont(BOLD);
            setForeground(new Color(8, 29, 39));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(new EmptyBorder(14, 16, 14, 16));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics raw) {
            Graphics2D g = (Graphics2D) raw.create();
            g.setPaint(new GradientPaint(0, 0, new Color(228, 255, 250),
                    0, getHeight(), new Color(91, 215, 204)));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g.setColor(new Color(255, 255, 255, 155));
            g.drawLine(13, 2, getWidth() - 14, 2);
            g.dispose();
            super.paintComponent(raw);
        }
    }

    private static class ResultCard extends GlassPanel {
        private WasteResult result;
        private String error;

        void showResult(WasteResult value) {
            result = value;
            error = null;
            repaint();
        }

        void showError(String message) {
            result = null;
            error = message;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics raw) {
            super.paintComponent(raw);
            Graphics2D g = (Graphics2D) raw.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int x = 28;
            int y = 45;
            g.setFont(new Font("SansSerif", Font.BOLD, 12));
            g.setColor(MUTED);
            g.drawString("RECOVERY ASSESSMENT", x, y);
            if (error != null) {
                g.setFont(new Font("SansSerif", Font.BOLD, 29));
                g.setColor(new Color(255, 150, 157));
                g.drawString("Invalid batch", x, y + 58);
                g.setFont(FONT);
                g.setColor(INK);
                g.drawString(error, x, y + 95);
            } else if (result == null) {
                g.setFont(new Font("SansSerif", Font.BOLD, 29));
                g.setColor(INK);
                g.drawString("Awaiting batch", x, y + 58);
                g.setFont(FONT);
                g.setColor(MUTED);
                g.drawString("Process a batch to see the material split.", x, y + 95);
            } else {
                g.setFont(new Font("SansSerif", Font.BOLD, 30));
                g.setColor(CYAN);
                g.drawString(result.getMethod(), x, y + 58);
                g.setFont(new Font("SansSerif", Font.BOLD, 38));
                g.setColor(INK);
                g.drawString(String.format(Locale.ROOT, "%.2f kg", result.getRecoverable()), x, y + 125);
                g.setFont(FONT);
                g.setColor(MUTED);
                g.drawString("recoverable material", x, y + 150);
                g.setColor(CYAN);
                g.fillRoundRect(x, y + 178, getWidth() - 56, 18, 9, 9);
                g.setColor(new Color(255, 255, 255, 150));
                g.fillRoundRect(x, y + 178, Math.max(8, getWidth() - 56), 18, 9, 9);
                g.setFont(new Font("SansSerif", Font.BOLD, 24));
                g.setColor(INK);
                g.drawString(String.format(Locale.ROOT, "%.2f kg", result.getResidual()), x, y + 250);
                g.setFont(FONT);
                g.setColor(MUTED);
                g.drawString("residual material", x, y + 275);
            }
            g.dispose();
        }
    }
}
