import javax.swing.*;
import java.awt.*;
import java.util.List;

public class Drawing extends JPanel {
    private List<Punct> polygonPoints;
    private Punct pointM;
    private boolean isInside;
    private boolean isOnEdge;

    public Drawing() {
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(new Color(139, 0, 0), 2));
        setPreferredSize(new Dimension(400, 500));
    }

    public void updateDrawing(List<Punct> polygonPoints, Punct pointM, String result) {
        this.polygonPoints = polygonPoints;
        this.pointM = pointM;
        this.isInside = result != null && result.contains("interiorul");
        this.isOnEdge = result != null && result.contains("frontiera");
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Enable anti-aliasing for smoother graphics
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        if (polygonPoints == null || polygonPoints.size() < 3) {
            // Draw placeholder when no polygon is defined
            g2d.setColor(Color.GRAY);
            g2d.setFont(new Font("Arial", Font.PLAIN, 14));
            String message = "Introduceți punctele poligonului și apăsați 'Calculează'";
            int textWidth = g2d.getFontMetrics().stringWidth(message);
            g2d.drawString(message, (getWidth() - textWidth) / 2, getHeight() / 2);
            return;
        }

        // Calculate scaling factors to fit the drawing in the panel
        double[] bounds = calculateBounds(polygonPoints, pointM);
        double minX = bounds[0], maxX = bounds[1], minY = bounds[2], maxY = bounds[3];

        // Add some padding
        double padding = 40;
        double width = getWidth() - 2 * padding;
        double height = getHeight() - 2 * padding;

        double scaleX = width / (maxX - minX + 1);
        double scaleY = height / (maxY - minY + 1);
        double scale = Math.min(scaleX, scaleY) * 0.8;

        // Draw coordinate system info
        drawCoordinateInfo(g2d, minX, maxX, minY, maxY, scale, padding);

        // Draw polygon (with inverted Y-axis)
        drawPolygon(g2d, scale, minX, maxY, padding, height);

        // Draw point M (with inverted Y-axis)
        drawPointM(g2d, scale, minX, maxY, padding, height);
    }

    private double[] calculateBounds(List<Punct> points, Punct m) {
        if (points == null || points.isEmpty()) {
            return new double[]{0, 10, 0, 10};
        }

        double minX = points.get(0).getX();
        double maxX = points.get(0).getX();
        double minY = points.get(0).getY();
        double maxY = points.get(0).getY();

        for (Punct p : points) {
            minX = Math.min(minX, p.getX());
            maxX = Math.max(maxX, p.getX());
            minY = Math.min(minY, p.getY());
            maxY = Math.max(maxY, p.getY());
        }

        if (m != null) {
            minX = Math.min(minX, m.getX());
            maxX = Math.max(maxX, m.getX());
            minY = Math.min(minY, m.getY());
            maxY = Math.max(maxY, m.getY());
        }

        // Ensure some minimum range
        if (maxX - minX < 1) {
            maxX = minX + 2;
            minX = minX - 1;
        }
        if (maxY - minY < 1) {
            maxY = minY + 2;
            minY = minY - 1;
        }

        return new double[]{minX, maxX, minY, maxY};
    }

    private void drawCoordinateInfo(Graphics2D g2d, double minX, double maxX, double minY, double maxY, double scale, double padding) {
        // Draw coordinate system info
        g2d.setColor(Color.DARK_GRAY);
        g2d.setFont(new Font("Arial", Font.PLAIN, 10));
        g2d.drawString(String.format("X: [%.1f, %.1f]", minX, maxX), 10, 15);
        g2d.drawString(String.format("Y: [%.1f, %.1f]", minY, maxY), 10, 30);
    }

    private void drawPolygon(Graphics2D g2d, double scale, double minX, double maxY, double padding, double panelHeight) {
        // Draw polygon lines (invert Y-axis: panelHeight - y)
        g2d.setColor(new Color(139, 0, 0));
        g2d.setStroke(new BasicStroke(2));

        for (int i = 0; i < polygonPoints.size(); i++) {
            Punct current = polygonPoints.get(i);
            Punct next = polygonPoints.get((i + 1) % polygonPoints.size());

            int x1 = (int) ((current.getX() - minX) * scale + padding);
            int y1 = (int) (panelHeight - ((current.getY() - minX) * scale + padding));
            int x2 = (int) ((next.getX() - minX) * scale + padding);
            int y2 = (int) (panelHeight - ((next.getY() - minX) * scale + padding));

            g2d.drawLine(x1, y1, x2, y2);
        }

        // Draw vertices
        g2d.setColor(new Color(139, 0, 0));
        for (Punct p : polygonPoints) {
            int x = (int) ((p.getX() - minX) * scale + padding);
            int y = (int) (panelHeight - ((p.getY() - minX) * scale + padding));
            g2d.fillOval(x - 4, y - 4, 8, 8);

            // Label the points
            g2d.setColor(Color.BLACK);
            g2d.setFont(new Font("Arial", Font.BOLD, 10));
            g2d.drawString("P" + (polygonPoints.indexOf(p) + 1), x + 6, y - 6);
            g2d.setColor(new Color(139, 0, 0));
        }

        // Fill polygon with semi-transparent color
        Polygon filledPolygon = new Polygon();
        for (Punct p : polygonPoints) {
            int x = (int) ((p.getX() - minX) * scale + padding);
            int y = (int) (panelHeight - ((p.getY() - minX) * scale + padding));
            filledPolygon.addPoint(x, y);
        }

        g2d.setColor(new Color(139, 0, 0, 50));
        g2d.fillPolygon(filledPolygon);
    }

    private void drawPointM(Graphics2D g2d, double scale, double minX, double maxY, double padding, double panelHeight) {
        if (pointM == null) return;

        int x = (int) ((pointM.getX() - minX) * scale + padding);
        int y = (int) (panelHeight - ((pointM.getY() - minX) * scale + padding));

        // Choose color based on location
        Color pointColor;
        if (isOnEdge) {
            pointColor = Color.BLUE;
        } else if (isInside) {
            pointColor = Color.GREEN;
        } else {
            pointColor = Color.RED;
        }

        // Draw point M
        g2d.setColor(pointColor);
        g2d.fillOval(x - 6, y - 6, 12, 12);
        g2d.setColor(Color.BLACK);
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawOval(x - 6, y - 6, 12, 12);

        // Draw a small 'M' in the center
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 10));
        g2d.drawString("M", x - 3, y + 3);

        // Draw coordinates near point M
        g2d.setColor(Color.DARK_GRAY);
        g2d.setFont(new Font("Arial", Font.PLAIN, 9));
        String coordText = String.format("M(%.1f, %.1f)", pointM.getX(), pointM.getY());
        g2d.drawString(coordText, x + 8, y - 8);
    }

    public void clearDrawing() {
        polygonPoints = null;
        pointM = null;
        repaint();
    }
}