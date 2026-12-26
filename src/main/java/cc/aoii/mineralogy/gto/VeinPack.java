// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy.gto;

import cc.aoii.mineralogy.Mineralogy;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.neoforge.event.AddPackFindersEvent;

import java.util.Locale;

/** Enable each pack alongside its layer. Moon Cheese needs Far Orbits, the others also need Core. */
public enum VeinPack {
    OVERWORLD, STELLARIS, STELLARIS_FAR_ORBITS, ALFHEIM, ANCIENT_WORLD, MOON_CHEESE;

    public void add(AddPackFindersEvent event) {
        String profile = name().toLowerCase(Locale.ROOT);
        event.addPackFinders(Identifier.fromNamespaceAndPath(Mineralogy.ID, "gtoceum/" + profile),
                PackType.SERVER_DATA, Component.literal("GregTech Mineralogy (" + profile + ")"),
                PackSource.BUILT_IN, true, Pack.Position.TOP);
    }
}
