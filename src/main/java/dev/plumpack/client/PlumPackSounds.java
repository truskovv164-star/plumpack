package dev.plumpack.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

/** Small client-only sound palette for PlumPack UI and module feedback. */
public final class PlumPackSounds {
    private PlumPackSounds() {}

    public static void feature(boolean enabled) {
        play(enabled ? SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME : SoundEvents.BLOCK_NOTE_BLOCK_BASS.value(),
                enabled ? 1.28F : 0.78F, 0.34F);
    }

    public static void menuOpen() {
        play(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 1.52F, 0.28F);
    }

    public static void menuClose() {
        play(SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME, 0.88F, 0.24F);
    }

    public static void click() {
        play(SoundEvents.UI_BUTTON_CLICK.value(), 1.12F, 0.20F);
    }

    private static void play(SoundEvent sound, float pitch, float volume) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!PlumPackFeatures.clientSounds || client == null || client.getSoundManager() == null) return;
        client.getSoundManager().play(PositionedSoundInstance.master(sound, pitch, volume));
    }
}
