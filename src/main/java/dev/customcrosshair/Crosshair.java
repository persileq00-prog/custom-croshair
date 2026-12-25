package dev.customcrosshair;

import java.util.Arrays;
import java.util.Base64;
import java.util.BitSet;

/** Jeden celownik. Klasa nie zalezy od Minecrafta. */
public class Crosshair {
    public static final int N = 31;
    public static final int C = N / 2;
    public static final String[] SHAPES =
            {"Krzyz", "T", "Kolko", "Kwadrat", "Romb", "Narozniki", "Daszek", "Nawiasy", "Sama kropka", "X", "Ramka"};

    /** Wzor 16x16: celownik w ramce. */
    private static final String[] FRAME = {
            ".......##.......",
            ".####..##..####.",
            ".####..##..####.",
            ".##....##....##.",
            ".##....##....##.",
            "................",
            "................",
            "#####..##..#####",
            "#####..##..#####",
            "................",
            "................",
            ".##....##....##.",
            ".##....##....##.",
            ".####..##..####.",
            ".####..##..####.",
            ".......##.......",
    };

    public boolean[] pixels = new boolean[N * N];

    // Ksztalt (generator)
    public int shape = 0, length = 5, gap = 3, thickness = 1, dot = 0, radius = 7;
    // Kolor
    public int r = 0, g = 255, b = 0, a = 255;
    public int size = 2, rotation = 0, offsetX = 0, offsetY = 0;
    // Obrys
    public boolean outline = true;
    public int outlineWidth = 1, outlineR = 0, outlineG = 0, outlineB = 0;
    // Efekty
    public boolean targetColor = true;
    public int targetR = 255, targetG = 0, targetB = 0;
    public boolean rainbow = false;
    public int rainbowSpeed = 3;
    public boolean dynamic = false;
    public int dynamicStrength = 3;

    public boolean get(int x, int y) {
        return x >= 0 && y >= 0 && x < N && y < N && pixels[y * N + x];
    }

    public void set(int x, int y, boolean on) {
        if (x >= 0 && y >= 0 && x < N && y < N) pixels[y * N + x] = on;
    }

    public void clear() {
        Arrays.fill(pixels, false);
    }

    public int argb() {
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    /** Rysuje ksztalt od nowa na podstawie ustawien generatora. */
    public void generate() {
        clear();
        if (shape == 10) {
            for (int y = 0; y < FRAME.length; y++) {
                for (int x = 0; x < FRAME[y].length(); x++) set(C - 7 + x, C - 7 + y, FRAME[y].charAt(x) == '#');
            }
            return;
        }
        int lo = -((thickness - 1) / 2), hi = thickness / 2;
        for (int y = 0; y < N; y++) {
            for (int x = 0; x < N; x++) {
                int dx = x - C, dy = y - C;
                int ax = Math.abs(dx), ay = Math.abs(dy);
                boolean vBand = dx >= lo && dx <= hi, hBand = dy >= lo && dy <= hi;
                boolean hArm = hBand && ax >= gap && ax < gap + length;
                boolean vArm = vBand && ay >= gap && ay < gap + length;
                boolean square = inRing(Math.max(ax, ay));
                boolean on = switch (shape) {
                    case 0 -> hArm || vArm;
                    case 1 -> hArm || (vArm && dy >= 0);
                    case 2 -> inRing((int) Math.round(Math.sqrt(dx * dx + dy * dy)));
                    case 3 -> square;
                    case 4 -> inRing(ax + ay);
                    case 5 -> square && ax > radius - length && ay > radius - length;
                    case 6 -> ax <= length && dy >= ax && dy < ax + thickness;
                    case 7 -> square && ax > radius - length;
                    case 9 -> Math.abs(ax - ay) <= thickness / 2 && ax >= gap && ax < gap + length;
                    default -> false;
                };
                int dotLo = -((dot - 1) / 2), dotHi = dot / 2;
                if (dot > 0 && dx >= dotLo && dx <= dotHi && dy >= dotLo && dy <= dotHi) on = true;
                pixels[y * N + x] = on;
            }
        }
    }

    private boolean inRing(int d) {
        return d <= radius && d > radius - thickness;
    }

    /** Siatka z pikselami odsunietymi od srodka o s (dynamiczny rozrzut). */
    public boolean[][] spread(int s) {
        boolean[][] out = new boolean[N + 2 * s][N + 2 * s];
        for (int y = 0; y < N; y++) {
            for (int x = 0; x < N; x++) {
                if (get(x, y)) out[y + s + s * side(y)][x + s + s * side(x)] = true;
            }
        }
        return out;
    }

    /** Po ktorej stronie srodka lezy kolumna lub wiersz (-1, 0, 1). */
    private int side(int i) {
        if (shape == 10) return i < C ? -1 : i > C + 1 ? 1 : 0; // srodek ma 2 pola
        return Integer.signum(i - C);
    }

    /** Kolejnosc pol w kodzie udostepniania. */
    private int[] values() {
        return new int[]{shape, length, gap, thickness, dot, radius, r, g, b, a, size, rotation, offsetX, offsetY,
                outline ? 1 : 0, outlineWidth, outlineR, outlineG, outlineB, targetColor ? 1 : 0, targetR, targetG,
                targetB, rainbow ? 1 : 0, rainbowSpeed, dynamic ? 1 : 0, dynamicStrength};
    }

    private static final int[][] LIMITS = {
            {0, 10}, {1, 15}, {0, 12}, {1, 6}, {0, 9}, {1, 15}, {0, 255}, {0, 255}, {0, 255}, {20, 255}, {1, 8},
            {0, 90}, {-50, 50}, {-50, 50}, {0, 1}, {1, 4}, {0, 255}, {0, 255}, {0, 255}, {0, 1}, {0, 255},
            {0, 255}, {0, 255}, {0, 1}, {1, 10}, {0, 1}, {1, 8}};

    public String toCode() {
        BitSet bits = new BitSet(N * N);
        for (int i = 0; i < pixels.length; i++) bits.set(i, pixels[i]);
        StringBuilder sb = new StringBuilder("CEL2");
        for (int v : values()) sb.append(';').append(v);
        return sb.append(';').append(Base64.getEncoder().encodeToString(bits.toByteArray())).toString();
    }

    /** Zwraca false i niczego nie zmienia, gdy kod jest bledny. */
    public boolean fromCode(String code) {
        try {
            String[] p = code.trim().split(";", -1);
            if (p.length != LIMITS.length + 2 || !p[0].equals("CEL2")) return false;
            int[] v = new int[LIMITS.length];
            for (int i = 0; i < v.length; i++) {
                v[i] = Integer.parseInt(p[i + 1]);
                if (v[i] < LIMITS[i][0] || v[i] > LIMITS[i][1]) return false;
            }
            BitSet bits = BitSet.valueOf(Base64.getDecoder().decode(p[p.length - 1]));
            if (bits.length() > N * N) return false;
            int i = 0;
            shape = v[i++]; length = v[i++]; gap = v[i++]; thickness = v[i++]; dot = v[i++]; radius = v[i++];
            r = v[i++]; g = v[i++]; b = v[i++]; a = v[i++];
            size = v[i++]; rotation = v[i++]; offsetX = v[i++]; offsetY = v[i++];
            outline = v[i++] == 1; outlineWidth = v[i++]; outlineR = v[i++]; outlineG = v[i++]; outlineB = v[i++];
            targetColor = v[i++] == 1; targetR = v[i++]; targetG = v[i++]; targetB = v[i++];
            rainbow = v[i++] == 1; rainbowSpeed = v[i++]; dynamic = v[i++] == 1; dynamicStrength = v[i];
            for (int k = 0; k < pixels.length; k++) pixels[k] = bits.get(k);
            return true;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
