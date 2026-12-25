package dev.customcrosshair;

import java.util.List;

/** Gotowe celowniki. Nakladaja tylko ksztalt i obrot, kolory zostaja uzytkownika. */
public final class Library {
    private Library() {}

    public record Entry(String name, int shape, int length, int gap, int thickness, int dot, int radius,
                        int rotation) {
        public void apply(Crosshair c) {
            c.shape = shape;
            c.length = length;
            c.gap = gap;
            c.thickness = thickness;
            c.dot = dot;
            c.radius = radius;
            c.rotation = rotation;
            c.generate();
            if (shape == 10) { // ten wzor ma tez wlasny kolor, bez obrysu
                c.r = 255;
                c.g = 255;
                c.b = 255;
                c.a = 255;
                c.rainbow = false;
                c.outline = false;
                c.targetColor = false; // zawsze bialy, tez na celu
            }
        }
    }

    // nazwa, ksztalt, dlugosc, przerwa, grubosc, kropka, promien, obrot
    public static final List<Entry> ALL = List.of(
            new Entry("Ramka", 10, 1, 0, 1, 0, 7, 0),
            new Entry("Klasyczny krzyz", 0, 5, 3, 1, 0, 7, 0),
            new Entry("Maly krzyz", 0, 3, 2, 1, 0, 7, 0),
            new Entry("Duzy krzyz", 0, 9, 4, 1, 0, 7, 0),
            new Entry("Gruby krzyz", 0, 6, 3, 3, 0, 7, 0),
            new Entry("Plus jak w Minecraft", 0, 5, 0, 1, 0, 7, 0),
            new Entry("Krzyz z kropka", 0, 5, 4, 1, 1, 7, 0),
            new Entry("Mini z kropka", 0, 2, 3, 1, 1, 7, 0),
            new Entry("Snajperski", 0, 13, 2, 1, 1, 7, 0),
            new Entry("Mala kropka", 8, 1, 0, 1, 1, 7, 0),
            new Entry("Kropka", 8, 1, 0, 1, 3, 7, 0),
            new Entry("Duza kropka", 8, 1, 0, 1, 5, 7, 0),
            new Entry("Male kolko", 2, 1, 0, 1, 0, 4, 0),
            new Entry("Kolko", 2, 1, 0, 1, 0, 8, 0),
            new Entry("Kolko z kropka", 2, 1, 0, 1, 1, 8, 0),
            new Entry("Duze kolko", 2, 1, 0, 2, 3, 13, 0),
            new Entry("T", 1, 6, 3, 1, 0, 7, 0),
            new Entry("T z kropka", 1, 5, 4, 2, 2, 7, 0),
            new Entry("X", 9, 6, 3, 1, 0, 7, 0),
            new Entry("X z kropka", 9, 5, 4, 1, 1, 7, 0),
            new Entry("Kwadrat z kropka", 3, 1, 0, 1, 1, 6, 0),
            new Entry("Romb", 4, 1, 0, 1, 1, 8, 0),
            new Entry("Narozniki", 5, 4, 0, 1, 1, 8, 0),
            new Entry("Daszek", 6, 6, 0, 2, 0, 7, 0),
            new Entry("Daszek z kropka", 6, 5, 0, 1, 1, 7, 0),
            new Entry("Nawiasy", 7, 3, 0, 1, 1, 8, 0),
            new Entry("Obrocony krzyz", 0, 5, 3, 1, 1, 7, 45));
}
