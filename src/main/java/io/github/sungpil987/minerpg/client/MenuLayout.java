package io.github.sungpil987.minerpg.client;

/** Pure layout geometry, independent of Minecraft and GUI scale. */
public record MenuLayout(int left, int top, int width, int height) {
    public static MenuLayout fit(int screenWidth, int screenHeight) {
        int w = Math.max(0, Math.min(390, screenWidth - 12));
        int h = Math.max(0, Math.min(244, screenHeight - 12));
        return new MenuLayout((screenWidth-w)/2, (screenHeight-h)/2, w, h);
    }
    public boolean usable() { return width >= 248 && height >= 190; }
    public int tabWidth() { return (width - 24) / 5; }
    public int tabX(int index) { return left + 8 + index * (tabWidth()+2); }
    public int bodyTop() { return top + 50; }
    public int footerY() { return top + height - 25; }
}
