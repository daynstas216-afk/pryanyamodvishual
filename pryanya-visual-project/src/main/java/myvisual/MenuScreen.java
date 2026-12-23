package myvisual;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MenuScreen extends Screen {
    private static final int W = 260, H = 130;

    public MenuScreen() {
        super(Text.literal("Пряня Визуал"));
    }

    @Override
    public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        super.render(c, mouseX, mouseY, delta);
        int x = (width - W) / 2, y = (height - H) / 2;
        c.fill(x, y, x + W, y + H, 0xE0151520);
        c.fillGradient(x, y, x + W, y + 22, 0xFFFF8800, 0xFFCC3377);
        c.drawCenteredTextWithShadow(textRenderer, title, width / 2, y + 7, 0xFFFFFFFF);

        Module[] all = Module.values();
        for (int i = 0; i < all.length; i++) {
            int bx = bx(i), by = by(i);
            boolean hover = inside(mouseX, mouseY, bx, by);
            int color = all[i].on ? (hover ? 0xFF33CC77 : 0xFF229955) : (hover ? 0xFF444455 : 0xFF2A2A38);
            c.fill(bx, by, bx + 120, by + 20, color);
            c.drawCenteredTextWithShadow(textRenderer, all[i].title, bx + 60, by + 6, 0xFFFFFFFF);
        }
    }

    private int bx(int i) { return (width - W) / 2 + 7 + (i % 2) * 126; }
    private int by(int i) { return (height - H) / 2 + 28 + (i / 2) * 24; }

    private boolean inside(double mx, double my, int x, int y) {
        return mx >= x && mx < x + 120 && my >= y && my < y + 20;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        Module[] all = Module.values();
        for (int i = 0; i < all.length; i++) {
            if (button == 0 && inside(mx, my, bx(i), by(i))) {
                all[i].on = !all[i].on;
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean shouldPause() { return false; }
}
