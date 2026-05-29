package com.redstonedev.thehiddentree.client.sound;

import com.redstonedev.thehiddentree.entity.KillerTreeEntity;
import com.redstonedev.thehiddentree.init.ModSounds;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class KillerTreeChaseSoundInstance extends AbstractTickableSoundInstance {
    private final KillerTreeEntity tree;

    public KillerTreeChaseSoundInstance(KillerTreeEntity entity) {
        super(ModSounds.CHASE_THEME.get(), SoundSource.HOSTILE, RandomSource.create());
        this.tree = entity;
        this.looping = true;
        this.delay = 0;
        this.volume = 1.0F;
        this.pitch = 1.0F;
        this.attenuation = Attenuation.LINEAR;
        this.x = entity.getX();
        this.y = entity.getY();
        this.z = entity.getZ();
    }

    @Override
    public void tick() {
        if (tree.isRemoved() || !tree.isAlive()) {
            this.stop();
            return;
        }
        this.x = tree.getX();
        this.y = tree.getY();
        this.z = tree.getZ();
    }
}
