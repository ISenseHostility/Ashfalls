package com.ashfalls.client;

import com.ashfalls.AshConfig;
import com.ashfalls.platform.Mc;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

/** Looping wind that is quieter and lower indoors, and fades out with the storm. */
public class WindSound extends AbstractTickableSoundInstance {
    private static final float INDOOR_VOLUME = 0.3F;
    private static final float INDOOR_PITCH = 0.55F;
    private static final float OUTDOOR_PITCH = 0.85F;

    public WindSound() {
        super(SoundEvent.createVariableRangeEvent(Mc.id("weather.wind")), SoundSource.WEATHER, SoundInstance.createUnseededRandom());
        looping = true;
        delay = 0;
        volume = 0.001F;
        pitch = OUTDOOR_PITCH;
        relative = true;
        attenuation = SoundInstance.Attenuation.NONE;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        float outdoors = StormView.outdoors();
        float target = StormClient.windStrength() * AshConfig.VOLUME.get().floatValue() * (INDOOR_VOLUME + (1 - INDOOR_VOLUME) * outdoors);
        volume += (target - volume) * 0.04F;
        pitch = INDOOR_PITCH + (OUTDOOR_PITCH - INDOOR_PITCH) * outdoors;
        if (target == 0 && volume < 0.005F) {
            stop();
        }
    }
}
