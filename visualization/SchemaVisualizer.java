package visualization;

import exceptions.GraphException;
import models.Graph;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
Draws the schema of a graph as a PNG image.

    SchemaVisualizer.saveImage(graph, "schema.png");

    - one circle per label, placed around a big circle
    - one line per (label -> label), with an arrow if the graph is directed
    - the text on each line = relationship type(s) and how many there are, e.g. "KNOWS (3)"
    - a small loop when a label points to itself
*/

public class SchemaVisualizer {

    private static final int WIDTH = 900;
    private static final int HEIGHT = 900;
    private static final int NODE_RADIUS = 60;

    private static final Color[] COLORS = {
            new Color(76, 142, 218), new Color(229, 107, 111), new Color(87, 167, 115),
            new Color(242, 165, 65), new Color(142, 108, 201), new Color(59, 179, 181)
    };

    public static <T> void saveImage(Graph<T> graph, String fileName) {
        saveImage(GraphSchema.of(graph), fileName);
    }

    public static void saveImage(GraphSchema schema, String fileName) {
        // Blank image + "pen" to draw on it
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // 1 ~ Position of each label: evenly spread around a circle
        List<String> labels = new ArrayList<>(schema.getNodeCounts().keySet());
        Map<String, int[]> positions = new LinkedHashMap<>();
        int ring = labels.size() == 1 ? 0 : 300;
        for (int i = 0; i < labels.size(); i++) {
            double angle = 2 * Math.PI * i / labels.size() - Math.PI / 2;
            int x = (int) (WIDTH / 2 + ring * Math.cos(angle));
            int y = (int) (HEIGHT / 2 + ring * Math.sin(angle));
            positions.put(labels.get(i), new int[]{x, y});
        }

        // 2 ~ Relationships first (so circles are drawn on top)
        g.setStroke(new BasicStroke(2));
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        for (String from : schema.getRelationships().keySet()) {
            for (String to : schema.getRelationships().get(from).keySet()) {
                String text = describe(schema.getRelationships().get(from).get(to));
                if (from.equals(to)) {
                    drawLoop(g, positions.get(from), text);
                } else {
                    // If there's also to -> from, shift this line a bit so both are visible
                    boolean bothWays = schema.isDirected() && schema.hasRelationship(to, from);
                    drawRelationship(g, positions.get(from), positions.get(to), text,
                            schema.isDirected(), bothWays ? 10 : 0);
                }
            }
        }

        // 3 ~ Labels as circles
        for (int i = 0; i < labels.size(); i++) {
            String label = labels.get(i);
            int[] p = positions.get(label);
            g.setColor(COLORS[i % COLORS.length]);
            g.fillOval(p[0] - NODE_RADIUS, p[1] - NODE_RADIUS, 2 * NODE_RADIUS, 2 * NODE_RADIUS);

            g.setColor(Color.WHITE);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
            drawCentered(g, label, p[0], p[1] - 8);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            drawCentered(g, schema.getNodeCounts().get(label) + " nodes", p[0], p[1] + 14);
        }

        g.dispose();
        try {
            ImageIO.write(image, "png", new File(fileName));
        } catch (IOException e) {
            throw new GraphException("Could not save image: " + fileName, e);
        }
    }

    // Line between two circles (from the edge of one to the edge of the other)
    private static void drawRelationship(Graphics2D g, int[] a, int[] b, String text, boolean directed, int shift) {
        double dx = b[0] - a[0], dy = b[1] - a[1];
        double length = Math.hypot(dx, dy);
        double ux = dx / length, uy = dy / length;     // direction a -> b
        double sx = -uy * shift, sy = ux * shift;      // sideways shift

        double x1 = a[0] + ux * NODE_RADIUS + sx, y1 = a[1] + uy * NODE_RADIUS + sy;
        double x2 = b[0] - ux * NODE_RADIUS + sx, y2 = b[1] - uy * NODE_RADIUS + sy;

        g.setColor(Color.GRAY);
        g.drawLine((int) x1, (int) y1, (int) x2, (int) y2);
        if (directed) drawArrowHead(g, x2, y2, Math.atan2(dy, dx));

        // Text in the middle of the line. If there are arrows both ways (shift != 0),
        // put it closer to the origin so the two texts don't overlap
        double t = shift == 0 ? 0.5 : 0.3;
        drawText(g, text, x1 + (x2 - x1) * t + sx, y1 + (y2 - y1) * t + sy);
    }

    // Small circle on top of the node for label -> same label
    private static void drawLoop(Graphics2D g, int[] p, String text) {
        g.setColor(Color.GRAY);
        g.drawOval(p[0] - 20, p[1] - NODE_RADIUS - 35, 40, 40);
        drawText(g, text, p[0], p[1] - NODE_RADIUS - 45);
    }

    // Text with a white box behind it, so it can be read on top of the lines
    private static void drawText(Graphics2D g, String text, double x, double y) {
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(text) + 8, h = fm.getHeight();
        g.setColor(Color.WHITE);
        g.fillRect((int) (x - w / 2.0), (int) (y - h / 2.0), w, h);
        g.setColor(Color.DARK_GRAY);
        drawCentered(g, text, x, y);
    }

    // {KNOWS=3, FIGHTS=1} -> "KNOWS (3), FIGHTS (1)".  Without a type, only the number: "3"
    private static String describe(Map<String, Integer> countByType) {
        List<String> parts = new ArrayList<>();
        countByType.forEach((type, count) ->
                parts.add(type.equals(GraphSchema.NO_TYPE) ? String.valueOf(count) : type + " (" + count + ")"));
        return String.join(", ", parts);
    }

    private static void drawArrowHead(Graphics2D g, double x, double y, double angle) {
        int size = 12;
        int[] xs = {(int) x, (int) (x - size * Math.cos(angle - 0.4)), (int) (x - size * Math.cos(angle + 0.4))};
        int[] ys = {(int) y, (int) (y - size * Math.sin(angle - 0.4)), (int) (y - size * Math.sin(angle + 0.4))};
        g.fillPolygon(xs, ys, 3);
    }

    private static void drawCentered(Graphics2D g, String text, double x, double y) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, (int) (x - fm.stringWidth(text) / 2.0), (int) (y + fm.getAscent() / 2.0 - 2));
    }
}
