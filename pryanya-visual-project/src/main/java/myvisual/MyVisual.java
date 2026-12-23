package myvisual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class MyVisual implements ClientModInitializer {
    private boolean gaveVision = false;

    @Override
    public void onInitializeClient() {
        // правый Shift - меню
        KeyBinding menu = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "Меню Пряня Визуал", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "Пряня Визуал"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menu.wasPressed()) client.setScreen(new MenuScreen());
            tick(client);
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> drawHud(context));

        // частицы при ударе
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (Module.HIT.on && world.isClient) {
                MinecraftClient.getInstance().particleManager.addEmitter(entity, ParticleTypes.ENCHANTED_HIT);
            }
            return ActionResult.PASS;
        });
    }

    private void tick(MinecraftClient client) {
        var p = client.player;
        if (p == null || client.world == null || client.isPaused()) return;

        if (Module.AUTO_SPRINT.on && client.options.forwardKey.isPressed() && !p.isSneaking()
                && !p.isUsingItem() && !p.horizontalCollision && p.getHungerManager().getFoodLevel() > 6) {
            p.setSprinting(true);
        }

        if (Module.FULLBRIGHT.on) {
            p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false, false));
            gaveVision = true;
        } else if (gaveVision) {
            p.removeStatusEffect(StatusEffects.NIGHT_VISION);
            gaveVision = false;
        }

        // косметика видна только тебе, смотри через F5
        if (client.options.getPerspective().isFirstPerson() || p.age % 3 != 0) return;
        var world = client.world;

        if (Module.HALO.on) {
            for (int i = 0; i < 16; i++) {
                double a = Math.PI * 2 * i / 16;
                world.addParticle(new DustParticleEffect(0xFFDD33, 0.5f),
                        p.getX() + Math.cos(a) * 0.35, p.getY() + p.getHeight() + 0.3,
                        p.getZ() + Math.sin(a) * 0.35, 0, 0, 0);
            }
        }

        if (Module.WINGS.on) {
            double yaw = Math.toRadians(p.bodyYaw);
            double backX = Math.sin(yaw) * 0.3, backZ = -Math.cos(yaw) * 0.3;
            for (int i = 1; i <= 8; i++) {
                double side = i * 0.13;
                double top = 1.2 + Math.sin(i / 8.0 * Math.PI) * 0.5;
                for (int dir = -1; dir <= 1; dir += 2) {
                    for (double h = top; h > top - 0.5; h -= 0.17) {
                        world.addParticle(new DustParticleEffect(0xFF66CC, 0.5f),
                                p.getX() + backX + Math.cos(yaw) * side * dir, p.getY() + h,
                                p.getZ() + backZ + Math.sin(yaw) * side * dir, 0, 0, 0);
                    }
                }
            }
        }

        if (Module.TRAIL.on && p.getVelocity().horizontalLengthSquared() > 0.005) {
            world.addParticle(ParticleTypes.HAPPY_VILLAGER, p.getX(), p.getY() + 0.2, p.getZ(), 0, 0, 0);
        }
    }

    private void drawHud(DrawContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!Module.HUD.on || client.player == null || client.options.hudHidden) return;

        int color = 0xFF55FFFF; // цвет текста
        context.drawTextWithShadow(client.textRenderer, "Пряня Визуал", 5, 5, 0xFFFFAA00);
        context.drawTextWithShadow(client.textRenderer, "FPS: " + client.getCurrentFps(), 5, 17, color);
        context.drawTextWithShadow(client.textRenderer, String.format("XYZ: %d %d %d",
                client.player.getBlockX(), client.player.getBlockY(), client.player.getBlockZ()), 5, 29, color);
        context.drawTextWithShadow(client.textRenderer,
                "Facing: " + client.player.getHorizontalFacing().asString(), 5, 41, color);

        // броня и прочность
        int y = 57;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST,
                EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = client.player.getEquippedStack(slot);
            if (stack.isEmpty()) continue;
            context.drawItem(stack, 5, y);
            if (stack.isDamageable()) {
                context.drawTextWithShadow(client.textRenderer,
                        String.valueOf(stack.getMaxDamage() - stack.getDamage()), 25, y + 4, color);
            }
            y += 18;
        }
    }
}
