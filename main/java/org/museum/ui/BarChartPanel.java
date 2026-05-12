package org.museum.ui.admin;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class BarChartPanel extends JPanel {

    private static final Color CLR_BG         = new Color(248, 247, 243);
    private static final Color CLR_TITLE      = new Color( 15,  23,  42);
    private static final Color CLR_AXIS       = new Color( 71,  85, 105);
    private static final Color CLR_GRID       = new Color(226, 232, 240);
    private static final Color CLR_TOOLTIP_BG = new Color( 15,  23,  42, 220);
    private static final Color CLR_TOOLTIP_FG = Color.WHITE;
    private static final Color[] BAR_PALETTE  = {
            new Color(212, 175,  55),   // gold
            new Color( 37,  99, 235),   // blue
            new Color( 22, 163,  74),   // green
            new Color(220,  38,  38),   // red
            new Color(139,  92, 246),   // purple
            new Color(234,  88,  12),   // orange
            new Color( 20, 184, 166),   // teal
    };

    private static final Font FONT_TITLE  = new Font("Georgia",   Font.BOLD,  14);
    private static final Font FONT_AXIS   = new Font("SansSerif", Font.PLAIN, 11);
    private static final Font FONT_VALUE  = new Font("SansSerif", Font.BOLD,  10);
    private static final Font FONT_TIP    = new Font("SansSerif", Font.PLAIN, 11);

    private static final int PAD_LEFT   = 60;
    private static final int PAD_RIGHT  = 20;
    private static final int PAD_TOP    = 50;
    private static final int PAD_BOTTOM = 55;
    private static final int BAR_GAP    = 8;

    private List<String> labels     = List.of();
    private List<Double> values     = List.of();
    private String       valuePrefix = "";
    private String       chartTitle  = "";

    private float  animProgress = 1.0f;   // 0.0 → 1.0
    private Timer  animTimer;

    private int    hoveredBar  = -1;
    private String tooltipText = "";
    private int    tooltipX, tooltipY;

    public BarChartPanel(String title) {
        this.chartTitle = title;
        setBackground(CLR_BG);
        setPreferredSize(new Dimension(500, 280));
        setMinimumSize(new Dimension(300, 200));

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) { updateHover(e.getX(), e.getY()); }
        });
    }

    public void setData(List<String> labels, List<Double> values, String valuePrefix) {
        this.labels      = labels;
        this.values      = values;
        this.valuePrefix = valuePrefix;
        startAnimation();
    }

    private void startAnimation() {
        if (animTimer != null && animTimer.isRunning()) animTimer.stop();
        animProgress = 0.0f;
        animTimer = new Timer(16, e -> {
            animProgress += 0.05f;
            if (animProgress >= 1.0f) { animProgress = 1.0f; ((Timer) e.getSource()).stop(); }
            repaint();
        });
        animTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,    RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        g2.setColor(CLR_BG);
        g2.fillRect(0, 0, w, h);

        g2.setFont(FONT_TITLE);
        g2.setColor(CLR_TITLE);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(chartTitle, (w - fm.stringWidth(chartTitle)) / 2, 28);

        if (labels.isEmpty()) {
            g2.setFont(FONT_AXIS);
            g2.setColor(CLR_AXIS);
            String noData = "No data available";
            g2.drawString(noData, (w - g2.getFontMetrics().stringWidth(noData)) / 2, h / 2);
            g2.dispose();
            return;
        }

        int chartX = PAD_LEFT;
        int chartY = PAD_TOP;
        int chartW = w - PAD_LEFT - PAD_RIGHT;
        int chartH = h - PAD_TOP  - PAD_BOTTOM;

        double maxVal = values.stream().mapToDouble(Double::doubleValue).max().orElse(1.0);
        double niceMax = niceMax(maxVal);

        int gridLines = 5;
        g2.setFont(FONT_AXIS);
        g2.setColor(CLR_AXIS);
        FontMetrics fmAxis = g2.getFontMetrics();

        for (int i = 0; i <= gridLines; i++) {
            double gridVal = niceMax * i / gridLines;
            int    gy      = chartY + chartH - (int)(chartH * i / gridLines);

            g2.setColor(CLR_GRID);
            g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT,
                    BasicStroke.JOIN_BEVEL, 0,
                    new float[]{4, 4}, 0));
            g2.drawLine(chartX, gy, chartX + chartW, gy);

            String label = formatAxisValue(gridVal);
            g2.setColor(CLR_AXIS);
            g2.setStroke(new BasicStroke(1f));
            g2.drawString(label, chartX - fmAxis.stringWidth(label) - 6,
                    gy + fmAxis.getAscent() / 2 - 1);
        }

        g2.setColor(CLR_AXIS);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(chartX, chartY,          chartX, chartY + chartH);          // Y
        g2.drawLine(chartX, chartY + chartH, chartX + chartW, chartY + chartH); // X

        int n       = labels.size();
        int barW    = (chartW - BAR_GAP * (n + 1)) / n;
        int barX    = chartX + BAR_GAP;

        for (int i = 0; i < n; i++) {
            double val         = values.get(i);
            int    fullBarH    = niceMax > 0 ? (int)(chartH * val / niceMax) : 0;
            int    animBarH    = (int)(fullBarH * easeOut(animProgress));
            int    bx          = barX;
            int    by          = chartY + chartH - animBarH;
            Color  barColor    = BAR_PALETTE[i % BAR_PALETTE.length];

            boolean hovered = (i == hoveredBar);
            g2.setColor(hovered ? barColor.brighter() : barColor);

            g2.fill(new RoundRectangle2D.Float(bx, by, barW, animBarH, 6, 6));

            if (animBarH > 6)
                g2.fillRect(bx, by + 6, barW, animBarH - 6);

            if (animProgress >= 1.0f && animBarH > 16) {
                g2.setFont(FONT_VALUE);
                g2.setColor(CLR_TITLE);
                String vLabel = valuePrefix + formatAxisValue(val);
                FontMetrics fmV = g2.getFontMetrics();
                int vx = bx + (barW - fmV.stringWidth(vLabel)) / 2;
                g2.drawString(vLabel, vx, by - 3);
            }

            g2.setFont(FONT_AXIS);
            g2.setColor(CLR_AXIS);
            String xLabel = truncate(labels.get(i), barW, g2.getFontMetrics());
            FontMetrics fmX = g2.getFontMetrics();
            int lx = bx + (barW - fmX.stringWidth(xLabel)) / 2;
            g2.drawString(xLabel, lx, chartY + chartH + 16);

            barX += barW + BAR_GAP;
        }

        if (hoveredBar >= 0 && !tooltipText.isEmpty()) {
            g2.setFont(FONT_TIP);
            FontMetrics fmTip = g2.getFontMetrics();
            int tw = fmTip.stringWidth(tooltipText) + 16;
            int th = fmTip.getHeight() + 10;
            int tx = Math.min(tooltipX + 12, w - tw - 4);
            int ty = Math.max(tooltipY - th - 4, 4);

            g2.setColor(CLR_TOOLTIP_BG);
            g2.fillRoundRect(tx, ty, tw, th, 8, 8);
            g2.setColor(CLR_TOOLTIP_FG);
            g2.drawString(tooltipText, tx + 8, ty + fmTip.getAscent() + 5);
        }

        g2.dispose();
    }

    private void updateHover(int mx, int my) {
        int w      = getWidth();
        int chartX = PAD_LEFT;
        int chartY = PAD_TOP;
        int chartW = w - PAD_LEFT - PAD_RIGHT;
        int chartH = getHeight() - PAD_TOP - PAD_BOTTOM;
        int n      = labels.size();
        if (n == 0) return;

        int barW   = (chartW - BAR_GAP * (n + 1)) / n;
        int barX   = chartX + BAR_GAP;
        int prev   = hoveredBar;

        hoveredBar = -1;
        for (int i = 0; i < n; i++) {
            if (mx >= barX && mx <= barX + barW
                    && my >= chartY && my <= chartY + chartH) {
                hoveredBar  = i;
                tooltipText = labels.get(i) + ": " + valuePrefix
                        + String.format("%,.2f", values.get(i));
                tooltipX    = mx;
                tooltipY    = my;
                break;
            }
            barX += barW + BAR_GAP;
        }
        if (hoveredBar != prev) repaint();
    }

    private float easeOut(float t) { return 1 - (1 - t) * (1 - t); }

    private double niceMax(double raw) {
        if (raw <= 0) return 1.0;
        double mag  = Math.pow(10, Math.floor(Math.log10(raw)));
        double nice = Math.ceil(raw / mag) * mag;
        return nice == 0 ? 1.0 : nice;
    }

    private String formatAxisValue(double v) {
        if (v >= 1_000_000) return String.format("%.1fM", v / 1_000_000);
        if (v >= 1_000)     return String.format("%.1fK", v / 1_000);
        return String.format("%.0f", v);
    }

    private String truncate(String s, int maxWidth, FontMetrics fm) {
        if (fm.stringWidth(s) <= maxWidth) return s;
        while (s.length() > 1 && fm.stringWidth(s + "…") > maxWidth)
            s = s.substring(0, s.length() - 1);
        return s + "…";
    }
}