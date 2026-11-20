package myutil;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;

/** Headless drawing sink. The original simulation owns all demand and order arithmetic. */
public final class GL {
    public static void ginit(Graphics g, int w, int h, Component c) {}
    public static void ortho2(double a, double b, double c, double d) {}
    public static void clear() {}
    public static void color(Color color) {}
    public static void move2(double x, double y) {}
    public static void draw2(double x, double y) {}
    public static void swapbuffers() {}
}
