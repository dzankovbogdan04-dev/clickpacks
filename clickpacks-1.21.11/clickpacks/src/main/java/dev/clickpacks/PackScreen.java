package dev.clickpacks;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import javax.imageio.ImageIO;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class PackScreen extends Screen {
    private static final int[] THEMES = {0xFF8B5CF6, 0xFF3B82F6, 0xFF22C55E, 0xFFEF4444, 0xFFF59E0B, 0xFFEC4899};
    private static final int[] PALETTE = {0xFF000000, 0xFFFFFFFF, 0xFF7F7F7F, 0xFFEF4444, 0xFFF97316, 0xFFFACC15,
            0xFF22C55E, 0xFF06B6D4, 0xFF3B82F6, 0xFF8B5CF6, 0xFFEC4899, 0xFF78350F};
    private static int theme = 0, tab = 0, pack = 1;

    private Items.Entry item = Items.ALL.get(tab).get(0);
    private final int[][] canvas = new int[16][16];
    private int color = PALETTE[3];
    private boolean dirty;
    private String status = "Рисуй или перетащи PNG в окно";

    public PackScreen() { super(Text.literal("ClickPacks")); load(); }

    private int left() { return (width - 400) / 2; }
    private int top() { return (height - 220) / 2; }

    private Path root() { return client == null ? net.minecraft.client.MinecraftClient.getInstance().getResourcePackDir().resolve("ClickPack" + pack)
            : client.getResourcePackDir().resolve("ClickPack" + pack); }
    private Path file() { return root().resolve("assets/minecraft/textures/" + item.tex() + ".png"); }

    private void load() {
        for (int[] row : canvas) java.util.Arrays.fill(row, 0);
        dirty = false;
        if (!Files.exists(file())) return;
        try {
            BufferedImage img = ImageIO.read(file().toFile());
            if (img.getWidth() == 16 && img.getHeight() == 16) {
                for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) canvas[x][y] = img.getRGB(x, y);
            } else status = "Прикреплён PNG " + img.getWidth() + "x" + img.getHeight();
        } catch (IOException e) { status = "Ошибка чтения"; }
    }

    private void write(String path, String text) throws IOException {
        Path p = root().resolve(path);
        Files.createDirectories(p.getParent());
        Files.writeString(p, text);
    }

    private void apply(BufferedImage img) {
        try {
            Files.createDirectories(file().getParent());
            ImageIO.write(img, "png", file().toFile());
            write("pack.mcmeta", "{\"pack\":{\"description\":\"ClickPacks\",\"min_format\":75,\"max_format\":75}}");
            // отдельная текстура чарки, иначе она общая с золотым яблоком
            if (item.tex().equals("item/cp_egapple")) {
                write("assets/minecraft/items/enchanted_golden_apple.json",
                        "{\"model\":{\"type\":\"minecraft:model\",\"model\":\"minecraft:item/cp_egapple\"}}");
                write("assets/minecraft/models/item/cp_egapple.json",
                        "{\"parent\":\"minecraft:item/generated\",\"textures\":{\"layer0\":\"minecraft:item/cp_egapple\"}}");
            }
            var manager = client.getResourcePackManager();
            manager.scanPacks();
            String id = "file/ClickPack" + pack;
            if (manager.getEnabledIds().contains(id)) client.reloadResources();
            else {
                manager.enable(id);
                client.options.refreshResourcePacks(manager);
            }
            status = "Применено: " + item.name();
        } catch (IOException e) { status = "Ошибка сохранения"; }
    }

    private void box(DrawContext c, int x, int y, int w, String label, boolean active) {
        c.fill(x, y, x + w, y + 14, active ? THEMES[theme] : 0xFF26262E);
        c.drawTextWithShadow(textRenderer, label, x + 4, y + 3, 0xFFFFFFFF);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        int l = left(), t = top();
        c.fill(l, t, l + 400, t + 220, 0xF0141418);
        c.fill(l, t, l + 400, t + 2, THEMES[theme]);
        for (int i = 0; i < 3; i++) box(c, l + 6 + i * 84, t + 8, 80, Items.TABS[i], i == tab);
        List<Items.Entry> list = Items.ALL.get(tab);
        for (int i = 0; i < list.size(); i++)
            box(c, l + 6 + (i % 2) * 114, t + 28 + (i / 2) * 17, 110, list.get(i).name(), list.get(i) == item);

        int cx = l + 260, cy = t + 28;
        for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) {
            int px = cx + x * 8, py = cy + y * 8;
            c.fill(px, py, px + 8, py + 8, (x + y) % 2 == 0 ? 0xFF3A3A42 : 0xFF2E2E36);
            c.fill(px, py, px + 8, py + 8, canvas[x][y]);
        }
        for (int i = 0; i < PALETTE.length; i++) {
            int px = cx + (i % 6) * 22, py = cy + 132 + (i / 6) * 14;
            if (PALETTE[i] == color) c.fill(px - 1, py - 1, px + 19, py + 13, THEMES[theme]);
            c.fill(px, py, px + 18, py + 12, PALETTE[i]);
        }
        box(c, l + 6, t + 184, 70, "Сохранить", true);
        box(c, l + 80, t + 184, 60, "Очистить", false);
        box(c, l + 144, t + 184, 50, "Пак " + pack, false);
        box(c, l + 198, t + 184, 50, "Цвет", true);
        c.drawTextWithShadow(textRenderer, status, l + 6, t + 205, 0xFFAAAAAA);
    }

    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private boolean paint(double mx, double my, int button) {
        int cx = left() + 260, cy = top() + 28;
        if (!in(mx, my, cx, cy, 128, 128)) return false;
        canvas[(int) (mx - cx) / 8][(int) (my - cy) / 8] = button == 1 ? 0 : color;
        dirty = true;
        return true;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int l = left(), t = top();
        // броня на теле не 16x16, поэтому только через PNG
        if (!item.tex().startsWith("entity/") && paint(mx, my, click.button())) return true;
        for (int i = 0; i < 3; i++) if (in(mx, my, l + 6 + i * 84, t + 8, 80, 14)) {
            tab = i; item = Items.ALL.get(i).get(0); load(); return true;
        }
        List<Items.Entry> list = Items.ALL.get(tab);
        for (int i = 0; i < list.size(); i++)
            if (in(mx, my, l + 6 + (i % 2) * 114, t + 28 + (i / 2) * 17, 110, 14)) {
                item = list.get(i);
                status = item.tex().startsWith("entity/") ? "Перетащи PNG 64x32" : item.name();
                load(); return true;
            }
        for (int i = 0; i < PALETTE.length; i++)
            if (in(mx, my, l + 260 + (i % 6) * 22, t + 160 + (i / 6) * 14, 18, 12)) { color = PALETTE[i]; return true; }
        if (in(mx, my, l + 6, t + 184, 70, 14)) {
            if (!dirty) { status = "Сначала что-нибудь нарисуй"; return true; }
            BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
            for (int x = 0; x < 16; x++) for (int y = 0; y < 16; y++) img.setRGB(x, y, canvas[x][y]);
            apply(img);
        } else if (in(mx, my, l + 80, t + 184, 60, 14)) {
            for (int[] row : canvas) java.util.Arrays.fill(row, 0);
            dirty = true;
        } else if (in(mx, my, l + 144, t + 184, 50, 14)) {
            pack = pack % 5 + 1; load();
        } else if (in(mx, my, l + 198, t + 184, 50, 14)) {
            theme = (theme + 1) % THEMES.length;
        }
        return true;
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        return !item.tex().startsWith("entity/") && paint(click.x(), click.y(), click.button());
    }

    @Override
    public void onFilesDropped(List<Path> paths) {
        try {
            BufferedImage img = ImageIO.read(paths.get(0).toFile());
            if (img == null) { status = "Нужен файл PNG"; return; }
            apply(img);
            load();
        } catch (IOException e) { status = "Не удалось открыть файл"; }
    }

    @Override
    public boolean shouldPause() { return false; }
}
