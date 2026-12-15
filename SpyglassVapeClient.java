package com.spyglassvape;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;

import java.util.Locale;

/**
 * CLIENT-ONLY. Works on any server (vanilla included); only you see the smoke.
 * Rename a spyglass so its name contains "vape".
 *   Hold right click = inhale (no zoom). Release = blow smoke.
 * Flavor words in the name change color: red, blue, green, mint, pink, purple,
 * yellow, orange, black, rainbow (else white).
 */
public class SpyglassVapeClient implements ClientModInitializer {
    public static final int MAX_INHALE = 100; // 5 seconds
    public static final int MIN_INHALE = 5;

    private static int inhale = 0;
    private static int exhaleLeft = 0;
    private static int exhaleTotal = 0;
    private static int color = 0xFFFFFF;
    private static boolean rainbow = false;

    public static boolean isVape(ItemStack stack) {
        if (stack == null || !stack.isOf(Items.SPYGLASS)) return false;
        Text name = stack.get(DataComponentTypes.CUSTOM_NAME);
        return name != null && name.getString().toLowerCase(Locale.ROOT).contains("vape");
    }

    private static int colorFor(String n) {
        if (n.contains("red") || n.contains("cherry") || n.contains("strawberry")) return 0xFF3B3B;
        if (n.contains("blue") || n.contains("ice") || n.contains("blueberry")) return 0x4DA6FF;
        if (n.contains("green") || n.contains("apple") || n.contains("lime")) return 0x55FF55;
        if (n.contains("mint")) return 0x7FFFD4;
        if (n.contains("pink") || n.contains("bubblegum")) return 0xFF8AD8;
        if (n.contains("purple") || n.contains("grape")) return 0xA855F7;
        if (n.contains("yellow") || n.contains("lemon") || n.contains("mango")) return 0xFFE94D;
        if (n.contains("orange")) return 0xFFA033;
        if (n.contains("black")) return 0x333333;
        return 0xFFFFFF;
    }

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(SpyglassVapeClient::tick);
    }

    private static void tick(MinecraftClient mc) {
        ClientPlayerEntity player = mc.player;
        ClientWorld world = mc.world;
        if (player == null || world == null) { inhale = 0; exhaleLeft = 0; return; }

        ItemStack active = player.isUsingItem() ? player.getActiveItem() : ItemStack.EMPTY;

        if (isVape(active)) {
            String name = active.get(DataComponentTypes.CUSTOM_NAME).getString().toLowerCase(Locale.ROOT);
            color = colorFor(name);
            rainbow = name.contains("rainbow");
            exhaleLeft = 0;

            if (inhale == 0) player.playSound(SoundEvents.BLOCK_FIRE_AMBIENT, 0.6f, 1.6f);
            if (inhale < MAX_INHALE) inhale++;
            if (inhale % 4 == 0) player.playSound(SoundEvents.BLOCK_CAMPFIRE_CRACKLE, 0.35f, 1.8f);

            Vec3d m = mouth(player);
            world.addParticleClient(ParticleTypes.SMALL_FLAME, m.x, m.y - 0.05, m.z, 0, 0, 0);
            return;
        }

        if (inhale > 0) {
            if (inhale >= MIN_INHALE) {
                exhaleTotal = Math.max(8, inhale / 2);
                exhaleLeft = exhaleTotal;
                player.playSound(SoundEvents.ENTITY_GENERIC_EXTINGUISH_FIRE, 0.5f, 1.4f);
                if (inhale >= MAX_INHALE) player.playSound(SoundEvents.ENTITY_PLAYER_BURP, 0.7f, 0.7f);
            }
            inhale = 0;
        }

        if (exhaleLeft > 0) {
            exhaleLeft--;
            Vec3d m = mouth(player);
            Vec3d look = player.getRotationVector();
            float progress = 1f - (exhaleLeft / (float) exhaleTotal);
            int count = 6 + (int) (10 * (1f - progress));
            int c = rainbow ? hsv((int) ((world.getTime() * 12) % 360)) : color;
            DustParticleEffect dust = new DustParticleEffect(c, 2.0f);

            for (int i = 0; i < count; i++) {
                world.addParticleClient(dust,
                        m.x + look.x * 0.2 + rnd(0.05), m.y + look.y * 0.2 + rnd(0.05), m.z + look.z * 0.2 + rnd(0.05),
                        look.x * 0.25 + rnd(0.03), look.y * 0.25 + 0.01 + rnd(0.03), look.z * 0.25 + rnd(0.03));
            }
            world.addParticleClient(ParticleTypes.CLOUD, m.x, m.y, m.z,
                    look.x * 0.1, 0.02, look.z * 0.1);
        }
    }

    private static Vec3d mouth(ClientPlayerEntity p) {
        return p.getEyePos().add(p.getRotationVector().multiply(0.35)).add(0, -0.12, 0);
    }

    private static double rnd(double r) { return (Math.random() - 0.5) * 2 * r; }

    private static int hsv(int hue) {
        float h = hue / 60f; int i = (int) h; float f = h - i;
        float q = 1 - f, t = f; float r, g, b;
        switch (i % 6) {
            case 0 -> { r = 1; g = t; b = 0; }
            case 1 -> { r = q; g = 1; b = 0; }
            case 2 -> { r = 0; g = 1; b = t; }
            case 3 -> { r = 0; g = q; b = 1; }
            case 4 -> { r = t; g = 0; b = 1; }
            default -> { r = 1; g = 0; b = q; }
        }
        return ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }
}
