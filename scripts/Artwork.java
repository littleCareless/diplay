// SPDX-License-Identifier: GPL-3.0-only
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Artwork is produced locally. No logo, captured image or recorded audio is read. */
class Artwork {
    static Path root;
    static void png(BufferedImage image, String name) throws IOException {
        Path p = root.resolve(name + ".png");
        Files.createDirectories(p.getParent());
        if (!ImageIO.write(image, "png", p.toFile())) throw new IOException(name);
    }
    static Graphics2D canvas(BufferedImage image) {
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g;
    }
    static void home(boolean kia) throws IOException {
        var img = new BufferedImage(192,192,BufferedImage.TYPE_INT_ARGB);
        var g = canvas(img);
        g.setPaint(new GradientPaint(0,0,new Color(0x123752),192,192,new Color(0x091525)));
        g.fillRoundRect(0,0,192,192,48,48);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(12,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        g.drawPolyline(new int[]{42,96,150},new int[]{90,43,90},3);
        g.drawPolyline(new int[]{56,56,136,136},new int[]{88,141,141,88},4);
        g.setColor(new Color(kia ? 0x5eebce : 0x84baff));
        g.fillRoundRect(84,100,24,47,9,9);
        g.dispose();
        png(img,"res/raw/ic_car_home");
        if (!kia) png(img,"res/raw/placeholder_icon");
    }
    // Only draw codes emitted by BydManeuverCodes.gaode. Unknown turns stay blank.
    static void hud(int code) throws IOException {
        var image = new BufferedImage(38,41,BufferedImage.TYPE_INT_ARGB);
        var g = canvas(image);
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(3.6f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
        if (code == 48) {
            g.drawLine(10,35,10,6);
            g.fillPolygon(new int[]{10,31,25,31,10},new int[]{6,6,13,20,20},5);
        } else if (code >= 13) {
            boolean clockwise = code > 34;
            if (clockwise) { g.translate(38,0); g.scale(-1,1); }
            g.drawArc(6,6,26,26,-50,295);
            g.fillPolygon(new int[]{10,18,19},new int[]{27,32,23},3);
            g.drawLine(19,33,19,39);
            if (code > 24) {
                if (clockwise) { g.translate(38,0); g.scale(-1,1); }
                int exit = code - (clockwise ? 34 : 24);
                g.setFont(new Font(Font.SANS_SERIF,Font.BOLD,13));
                String label = Integer.toString(exit);
                g.drawString(label,19-g.getFontMetrics().stringWidth(label)/2,24);
            }
        } else {
            if (code%2 == 0) { g.translate(38,0); g.scale(-1,1); }
            if (code==9 || code==10) {
                g.drawLine(29,36,29,16);
                g.drawArc(9,6,20,20,0,180);
                g.drawLine(9,16,9,27);
                g.fillPolygon(new int[]{2,9,16},new int[]{22,33,22},3);
            } else {
                int angle = code==11 ? 0 : code<=2 ? -90 : code<=4 ? -45 : -135;
                g.drawLine(19,37,19,20);
                g.rotate(Math.toRadians(angle),19,20);
                g.drawLine(19,20,19,10);
                g.fillPolygon(new int[]{11,19,27},new int[]{14,3,14},3);
            }
        }
        g.dispose();
        png(image,"assets/byd-hud-icons/0x"+Integer.toHexString(code));
    }
    public static void main(String[] args) throws IOException {
        root = Path.of(args[0]);
        boolean kia = args[2].equals("kiaplay");
        if (args[1].equals("common")) { home(kia); return; }
        for (int code : new int[]{1,2,3,4,7,8,9,10,11,13,48}) hud(code);
        for (int code=24;code<=44;code++) hud(code);
        Files.createDirectories(root.resolve("assets"));
        try(var out = new BufferedOutputStream(Files.newOutputStream(root.resolve("assets/navigation_test.pcm")))) {
            for(int i=0;i<44100;i++) {
                double envelope = Math.min(1,Math.min(i,44099-i)/2205.0);
                int sample = (int)(3200*envelope*Math.sin(2*Math.PI*440*i/44100));
                out.write(sample); out.write(sample>>8);
            }
        }
    }
}
