// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;

import java.util.List;

/** Biomes use names so an absent optional terrain mod never invalidates a whole vein. */
record Region(int y, List<Identifier> biomes, boolean only, int amount, Identifier from) {
    static final Codec<Region> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("y").forGetter(Region::y),
            Identifier.CODEC.listOf(1, 256).fieldOf("biomes").forGetter(Region::biomes),
            Codec.BOOL.fieldOf("only").forGetter(Region::only),
            Codec.intRange(1, Integer.MAX_VALUE).fieldOf("amount").forGetter(Region::amount),
            Identifier.CODEC.fieldOf("from").forGetter(Region::from)).apply(instance, Region::new));
}
