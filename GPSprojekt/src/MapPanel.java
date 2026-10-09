import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;

@SuppressWarnings("serial")
public class MapPanel extends JPanel {
    private static final double SCALE = 0.9;
    private final IGraph model;
    private double rotation = 0.0;
    private double minDataX, maxDataX, minDataY, maxDataY;
    private double midDataX, midDataY, scaleX, scaleY;
    private final Stroke vertexStroke = new BasicStroke(1);
    private final Stroke pathStroke = new BasicStroke(3);

    public MapPanel(IGraph model) {
        super(true);
        this.model = model;
        this.setBackground(Color.WHITE);
        setFocusable(true);
        requestFocus();
        addListeners();
    }

    private void findLimits() {
        boolean first = true;
        for (Vertex v : model.getVertices()) {
            double x = v.getLongitude();
            double y = v.getLatitude();
            if (first) {
                minDataX = maxDataX = x;
                minDataY = maxDataY = y;
                first = false;
            } else {
                if (x < minDataX) {
                    minDataX = x;
                }
                if (x > maxDataX) {
                    maxDataX = x;
                }
                if (y < minDataY) {
                    minDataY = y;
                }
                if (y > maxDataY) {
                    maxDataY = y;
                }
            }
        }
    }

    public void addListeners() {
        this.addKeyListener(
                new KeyAdapter() {
                    public void keyPressed(KeyEvent e) {
                        switch (e.getKeyCode()) {
                            case KeyEvent.VK_ENTER:
                            case KeyEvent.VK_SPACE:
                            case KeyEvent.VK_C:
                                model.clear();
                                break;
                            case KeyEvent.VK_LEFT:
                                rotation -= 0.05;
                                break;
                            case KeyEvent.VK_RIGHT:
                                rotation += 0.05;
                                break;
                        }
                        repaint();
                    }

                    public void keyReleased(KeyEvent e) {
                        repaint();
                    }
                });

        MouseAdapter mouseHandler =
                new MouseAdapter() {
                    private double x3, y3;

                    private void handle(MouseEvent e, boolean dragged) {
                        if (!dragged) {
                            x3 = e.getX();
                            y3 = e.getY();
                            Vertex v = findVertex(x3, y3);
                            if (v != null) {
                                Vertex sv = model.getStartVertex();
                                if (sv != null && v != sv) {
                                    model.setTargetVertex(v);
                                } else {
                                    model.findShortestPath(v);
                                }
                            } else {
                                model.clear();
                            }
                        } else {
                            double x2 = getWidth() / 2.0;
                            double y2 = getHeight() / 2.0;
                            double x1 = e.getX();
                            double y1 = e.getY();
                            double dotp = (x1 - x2) * (x3 - x2) + (y1 - y2) * (y3 - y2);
                            double mag =
                                    Math.sqrt(
                                            ((x1 - x2) * (x1 - x2) + (y1 - y2) * (y1 - y2))
                                                    * ((x3 - x2) * (x3 - x2)
                                                            + (y3 - y2) * (y3 - y2)));
                            if (mag == 0) {
                                return;
                            }
                            double cosv = dotp / mag;
                            double v = Math.acos(cosv);
                            double crossp = (x1 - x2) * (y3 - y2) - (y1 - y2) * (x3 - x2);
                            if (crossp <= 0) {
                                rotation += v;
                            } else {
                                rotation -= v;
                            }
                            x3 = x1;
                            y3 = y1;
                        }
                        repaint();
                    }

                    @Override
                    public void mousePressed(MouseEvent e) {
                        handle(e, false);
                    }

                    @Override
                    public void mouseDragged(MouseEvent e) {
                        handle(e, true);
                    }
                };
        this.addMouseListener(mouseHandler);
        this.addMouseMotionListener(mouseHandler);
    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        int width = getWidth();
        int height = getHeight();
        var g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        findLimits();
        double dataWidth = maxDataX - minDataX;
        double dataHeight = maxDataY - minDataY;
        midDataX = minDataX + dataWidth / 2;
        midDataY = minDataY + dataHeight / 2;
        scaleX = width / dataWidth;
        scaleY = height / dataHeight;
        if (model.getStartVertex() != null) {
            if (model.getTargetVertex() != null) {
                Vertex tv = model.getTargetVertex();
                printShortestPath(g2d, tv, 5, 15, 15);
            } else {
                g2d.drawString(model.getStartVertex().toString(), 5, 15);
            }
        }
        g2d.drawRect(0, 0, width, height);
        g2d.translate(width / 2, height / 2);
        g2d.rotate(rotation);
        for (Vertex v : model.getVertices()) {
            double x = v.getLongitude();
            double y = v.getLatitude();
            int pixelX = (int) (0.5 + SCALE * scaleX * (x - midDataX));
            int pixelY = (int) (0.5 - SCALE * scaleY * (y - midDataY));
            g2d.setColor(Color.black);
            g2d.setStroke(vertexStroke);
            int radius = (v.equals(model.getStartVertex())) ? 12 : 4;
            g2d.fillOval(pixelX - radius / 2, pixelY - radius / 2, radius, radius);
            g2d.drawOval(pixelX - radius / 2, pixelY - radius / 2, radius, radius);
            g2d.setStroke(vertexStroke);
            g2d.setColor(Color.lightGray);
            for (Edge e : v.getEdges()) {
                Vertex v2 = e.getFromVertex();
                double x2 = v2.getLongitude();
                double y2 = v2.getLatitude();
                int pixelX2 = (int) (0.5 + SCALE * scaleX * (x2 - midDataX));
                int pixelY2 = (int) (0.5 - SCALE * scaleY * (y2 - midDataY));
                g2d.drawLine(pixelX, pixelY, pixelX2, pixelY2);
            }
        }
        g2d.setStroke(pathStroke);
        // A target shows one predecessor chain; otherwise show the spanning tree.
        if (model.getTargetVertex() != null) {
            drawThisPath(g2d, model.getTargetVertex());
        } else {
            for (Vertex v : model.getVertices()) {
                drawThisPath(g2d, v);
            }
        }
    }

    private void drawThisPath(Graphics2D g2d, Vertex target) {
        for (Vertex v2 = target;
                v2 != null && v2 != model.getStartVertex();
                v2 = v2.getPredecessor()) {
            double x = v2.getLongitude();
            double y = v2.getLatitude();
            int pixelX = (int) (0.5 + SCALE * scaleX * (x - midDataX));
            int pixelY = (int) (0.5 - SCALE * scaleY * (y - midDataY));
            Vertex pv = v2.getPredecessor();
            g2d.setColor(Color.blue);
            if (pv != null) {
                double x2 = pv.getLongitude();
                double y2 = pv.getLatitude();
                int pixelX2 = (int) (0.5 + SCALE * scaleX * (x2 - midDataX));
                int pixelY2 = (int) (0.5 - SCALE * scaleY * (y2 - midDataY));
                g2d.drawLine(pixelX, pixelY, pixelX2, pixelY2);
            }
        }
    }

    private void printShortestPath(Graphics2D g2d, Vertex target, int x, int y, int lineHeight) {
        while (target != null) {
            String out =
                    String.format("%4.0f km %s", target.getDistance() / 1000.0, target.toString());
            g2d.drawString(out, x, y);
            y += lineHeight;
            target = target.getPredecessor();
        }
    }

    private Vertex findVertex(double mx, double my) {
        int width = getWidth();
        int height = getHeight();
        findLimits();
        double dataWidth = maxDataX - minDataX;
        double dataHeight = maxDataY - minDataY;
        double midDataX = minDataX + dataWidth / 2;
        double midDataY = minDataY + dataHeight / 2;
        double scaleX = width / dataWidth;
        double scaleY = height / dataHeight;
        mx -= width / 2;
        my -= height / 2;
        // Undo the display rotation before mapping the mouse position to coordinates.
        double rotatedMouseX = mx * Math.cos(-rotation) - my * Math.sin(-rotation);
        my = mx * Math.sin(-rotation) + my * Math.cos(-rotation);
        mx = rotatedMouseX;

        for (Vertex v : model.getVertices()) {
            double vx = v.getLongitude();
            double vy = v.getLatitude();

            double tx = midDataX + mx / (SCALE * scaleX);
            double ty = midDataY - my / (SCALE * scaleY);
            double r = 5;
            double tolerance = (r / SCALE) * Math.max(1.0 / scaleX, 1.0 / scaleY);

            if ((vx - tx) * (vx - tx) + (vy - ty) * (vy - ty) < tolerance * tolerance) {
                return v;
            }
        }
        return null;
    }
}
