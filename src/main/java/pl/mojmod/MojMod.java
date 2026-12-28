package pl.mojmod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class MojMod implements ClientModInitializer {
    static boolean fullbright, okienko, fakePing, dodanoEfekt;
    static int kolor = 0;
    static final int[] KOLORY = {0xFF8E44AD, 0xFF2980B9, 0xFF27AE60, 0xFFC0392B};

    @Override
    public void onInitializeClient() {
        KeyBinding menu = klawisz("Otworz menu", GLFW.GLFW_KEY_RIGHT_CONTROL);
        KeyBinding wyjdz = klawisz("Szybkie wyjscie", GLFW.GLFW_KEY_N);

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new Menu());
            while (wyjdz.wasPressed()) {
                if (mc.world != null) {
                    mc.world.disconnect();
                    mc.disconnect(new TitleScreen());
                }
            }
            if (mc.player == null) return;
            if (fullbright) {
                mc.player.addStatusEffect(new StatusEffectInstance(
                        StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
                dodanoEfekt = true;
            } else if (dodanoEfekt) {
                mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
                dodanoEfekt = false;
            }
        });

        HudRenderCallback.EVENT.register((ctx, tick) -> hud(ctx));
    }

    static KeyBinding klawisz(String nazwa, int kod) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyBinding(nazwa, InputUtil.Type.KEYSYM, kod, "Moj Mod"));
    }

    static void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (fakePing) ctx.drawTextWithShadow(mc.textRenderer, "Ping: 250 ms (zart)", 5, 5, 0xFFFF5555);
        if (!okienko || !(mc.targetedEntity instanceof PlayerEntity p) || p.isInvisible()) return;
        ctx.fill(5, 20, 175, 130, 0x90000000);
        ctx.fill(5, 20, 175, 22, KOLORY[kolor]);
        ctx.drawTextWithShadow(mc.textRenderer, p.getName().getString(), 10, 27, -1);
        ctx.drawTextWithShadow(mc.textRenderer,
                "Serca: " + Math.round(p.getHealth() / 2), 10, 39, 0xFFFF5555);
        ItemStack[] rzeczy = {p.getMainHandStack(), p.getOffHandStack(),
                p.getInventory().getArmorStack(3), p.getInventory().getArmorStack(2)};
        int y = 52;
        for (ItemStack s : rzeczy) {
            if (s.isEmpty()) continue;
            ctx.drawItem(s, 10, y);
            ctx.drawTextWithShadow(mc.textRenderer, s.getName(), 30, y + 4, -1);
            y += 18;
        }
    }

    static class Menu extends Screen {
        private final long start = System.currentTimeMillis();
        private int zakladka = 0;
        private final String[] zakladki = {"Mody", "Troll", "Ustawienia"};

        Menu() { super(Text.literal("Moj Mod")); }

        @Override
        public boolean shouldPause() { return false; }

        private String[] opcje() {
            if (zakladka == 0) return new String[]{
                    "Fullbright: " + stan(fullbright), "Okienko przeciwnika: " + stan(okienko)};
            if (zakladka == 1) return new String[]{"Fake ping: " + stan(fakePing)};
            return new String[]{"Zmien kolor"};
        }

        private static String stan(boolean b) { return b ? "WL" : "WYL"; }

        @Override
        public void render(DrawContext ctx, int mx, int my, float delta) {
            super.render(ctx, mx, my, delta);
            float a = Math.min(1f, (System.currentTimeMillis() - start) / 200f);
            int x = width / 2 - 120;
            int y = height / 2 - 70 + (int) ((1 - a) * (1 - a) * 60);
            ctx.fill(x, y, x + 240, y + 140, 0xE0151515);
            ctx.fill(x, y, x + 240, y + 3, KOLORY[kolor]);
            for (int i = 0; i < zakladki.length; i++) {
                if (i == zakladka) ctx.fill(x + i * 80, y + 3, x + i * 80 + 80, y + 23, KOLORY[kolor]);
                ctx.drawCenteredTextWithShadow(textRenderer, zakladki[i], x + i * 80 + 40, y + 9, -1);
            }
            String[] o = opcje();
            for (int i = 0; i < o.length; i++) {
                int oy = y + 34 + i * 26;
                boolean hover = mx >= x + 10 && mx < x + 230 && my >= oy && my < oy + 20;
                ctx.fill(x + 10, oy, x + 230, oy + 20, hover ? 0xFF3A3A3A : 0xFF262626);
                ctx.drawCenteredTextWithShadow(textRenderer, o[i], width / 2, oy + 6, -1);
            }
        }

        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            int x = width / 2 - 120, y = height / 2 - 70;
            if (mx < x || mx >= x + 240) return false;
            if (my >= y && my < y + 23) {
                zakladka = (int) ((mx - x) / 80);
                return true;
            }
            for (int i = 0; i < opcje().length; i++) {
                int oy = y + 34 + i * 26;
                if (my < oy || my >= oy + 20) continue;
                if (zakladka == 0 && i == 0) fullbright = !fullbright;
                else if (zakladka == 0) okienko = !okienko;
                else if (zakladka == 1) fakePing = !fakePing;
                else kolor = (kolor + 1) % KOLORY.length;
                return true;
            }
            return false;
        }
    }
}
