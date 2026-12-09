package client;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.Arrays;
import java.util.Locale;

import static client.UITheme.*;

public class VectorIcon implements Icon {
    public enum Kind {
        SHIELD, HOME, LIST, BELL, USERS, PLUS, SEARCH, REFRESH, LOGOUT,
        CHEVRON_RIGHT, CHECK, ALERT, INFO, USER, ARROW_LEFT, SEND, CLOCK
    }

    private final Kind kind;
    private final int size;
    private final Color color;

    public VectorIcon(Kind kind, int size, Color color) {
        this.kind = kind;
        this.size = size;
        this.color = color;
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.translate(x, y);
        float s = size / 24f;
        g2.scale(s, s);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (kind) {
            case SHIELD -> {
                Path2D p = new Path2D.Float();
                p.moveTo(12, 2.5);
                p.lineTo(20, 6);
                p.lineTo(20, 11.5);
                p.curveTo(20, 16.5, 16.5, 20, 12, 21.5);
                p.curveTo(7.5, 20, 4, 16.5, 4, 11.5);
                p.lineTo(4, 6);
                p.closePath();
                g2.draw(p);
                g2.draw(new Line2D.Float(8, 12.5f, 10.5f, 12.5f));
                g2.draw(new Line2D.Float(10.5f, 12.5f, 11.8f, 9f));
                g2.draw(new Line2D.Float(11.8f, 9f, 13.5f, 15.5f));
                g2.draw(new Line2D.Float(13.5f, 15.5f, 14.8f, 12.5f));
                g2.draw(new Line2D.Float(14.8f, 12.5f, 16.5f, 12.5f));
            }
            case HOME -> {
                g2.draw(new RoundRectangle2D.Float(3.5f, 3.5f, 7, 7, 2, 2));
                g2.draw(new RoundRectangle2D.Float(13.5f, 3.5f, 7, 7, 2, 2));
                g2.draw(new RoundRectangle2D.Float(3.5f, 13.5f, 7, 7, 2, 2));
                g2.draw(new RoundRectangle2D.Float(13.5f, 13.5f, 7, 7, 2, 2));
            }
            case LIST -> {
                g2.draw(new RoundRectangle2D.Float(4, 3.5f, 16, 17, 2.5f, 2.5f));
                g2.draw(new Line2D.Float(8, 8.5f, 16, 8.5f));
                g2.draw(new Line2D.Float(8, 12.5f, 16, 12.5f));
                g2.draw(new Line2D.Float(8, 16.5f, 13, 16.5f));
            }
            case BELL -> {
                Path2D p = new Path2D.Float();
                p.moveTo(6, 16);
                p.lineTo(6, 10);
                p.curveTo(6, 6.5, 8.5, 4, 12, 4);
                p.curveTo(15.5, 4, 18, 6.5, 18, 10);
                p.lineTo(18, 16);
                g2.draw(p);
                g2.draw(new Line2D.Float(4, 16, 20, 16));
                g2.draw(new Arc2D.Float(9.5f, 16.5f, 5, 4, 180, 180, Arc2D.OPEN));
            }
            case USERS -> {
                g2.draw(new Ellipse2D.Float(6.5f, 4.5f, 6, 6));
                Path2D p = new Path2D.Float();
                p.moveTo(3.5, 19);
                p.curveTo(3.5, 15.5, 6.5, 14, 9.5, 14);
                p.curveTo(12.5, 14, 15.5, 15.5, 15.5, 19);
                g2.draw(p);
                g2.draw(new Arc2D.Float(14, 5, 4.5f, 5, -70, 140, Arc2D.OPEN));
                Path2D p2 = new Path2D.Float();
                p2.moveTo(17.5, 14.5);
                p2.curveTo(19.5, 15, 20.5, 16.5, 20.5, 19);
                g2.draw(p2);
            }
            case PLUS -> {
                g2.draw(new Line2D.Float(12, 5, 12, 19));
                g2.draw(new Line2D.Float(5, 12, 19, 12));
            }
            case SEARCH -> {
                g2.draw(new Ellipse2D.Float(4.5f, 4.5f, 12, 12));
                g2.draw(new Line2D.Float(15, 15, 20, 20));
            }
            case REFRESH -> {
                g2.draw(new Arc2D.Float(4.5f, 4.5f, 15, 15, 35, 290, Arc2D.OPEN));
                Path2D a = new Path2D.Float();
                a.moveTo(16, 4.5);
                a.lineTo(19.5, 4.5);
                a.lineTo(19.5, 8);
                g2.draw(a);
            }
            case LOGOUT -> {
                Path2D box = new Path2D.Float();
                box.moveTo(10, 4);
                box.lineTo(5.5, 4);
                box.curveTo(4.5, 4, 4, 4.5, 4, 5.5);
                box.lineTo(4, 18.5);
                box.curveTo(4, 19.5, 4.5, 20, 5.5, 20);
                box.lineTo(10, 20);
                g2.draw(box);
                g2.draw(new Line2D.Float(10, 12, 20, 12));
                Path2D arr = new Path2D.Float();
                arr.moveTo(16, 8);
                arr.lineTo(20, 12);
                arr.lineTo(16, 16);
                g2.draw(arr);
            }
            case CHEVRON_RIGHT -> {
                Path2D p = new Path2D.Float();
                p.moveTo(9, 6);
                p.lineTo(15, 12);
                p.lineTo(9, 18);
                g2.draw(p);
            }
            case ARROW_LEFT -> {
                g2.draw(new Line2D.Float(19, 12, 5, 12));
                Path2D p = new Path2D.Float();
                p.moveTo(10.5, 6.5);
                p.lineTo(5, 12);
                p.lineTo(10.5, 17.5);
                g2.draw(p);
            }
            case CHECK -> {
                Path2D p = new Path2D.Float();
                p.moveTo(5, 12.5);
                p.lineTo(10, 17.5);
                p.lineTo(19, 7);
                g2.draw(p);
            }
            case ALERT -> {
                Path2D p = new Path2D.Float();
                p.moveTo(12, 3.5);
                p.lineTo(21, 19.5);
                p.lineTo(3, 19.5);
                p.closePath();
                g2.draw(p);
                g2.draw(new Line2D.Float(12, 9.5f, 12, 14f));
                g2.fill(new Ellipse2D.Float(11, 16, 2, 2));
            }
            case INFO -> {
                g2.draw(new Ellipse2D.Float(3.5f, 3.5f, 17, 17));
                g2.draw(new Line2D.Float(12, 11, 12, 16.5f));
                g2.fill(new Ellipse2D.Float(11, 7.2f, 2, 2));
            }
            case USER -> {
                g2.draw(new Ellipse2D.Float(8, 4.5f, 8, 8));
                Path2D p = new Path2D.Float();
                p.moveTo(4.5, 20);
                p.curveTo(4.5, 15.8, 7.8, 14, 12, 14);
                p.curveTo(16.2, 14, 19.5, 15.8, 19.5, 20);
                g2.draw(p);
            }
            case SEND -> {
                Path2D p = new Path2D.Float();
                p.moveTo(20.5, 4);
                p.lineTo(3.5, 11);
                p.lineTo(10.5, 13.8);
                p.lineTo(13.5, 20.5);
                p.closePath();
                g2.draw(p);
                g2.draw(new Line2D.Float(20.5f, 4, 10.5f, 13.8f));
            }
            case CLOCK -> {
                g2.draw(new Ellipse2D.Float(3.5f, 3.5f, 17, 17));
                g2.draw(new Line2D.Float(12, 7.5f, 12, 12));
                g2.draw(new Line2D.Float(12, 12, 15.5f, 14));
            }
        }
        g2.dispose();
    }
}
