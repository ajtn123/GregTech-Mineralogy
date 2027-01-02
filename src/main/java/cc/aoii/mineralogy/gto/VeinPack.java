// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy.gto;

import cc.aoii.mineralogy.Mineralogy;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.AddPackFindersEvent;

import java.util.Locale;

/** Use the same mod requirements for the data pack and the content it references. */
public enum VeinPack {
    OVERWORLD, STELLARIS, ALFHEIM, PELARA_MIRROR;

    public boolean enabled() {
        var mods = ModList.get();
        return mods.isLoaded("gtoceum_core") && switch (this) {
            case OVERWORLD -> true;
            case STELLARIS -> mods.isLoaded("stellaris") && mods.isLoaded("stellaris_far_orbits");
            case ALFHEIM -> mods.isLoaded("masterfulbotany");
            case PELARA_MIRROR -> mods.isLoaded("ae2");
        };
    }

    public void add(AddPackFindersEvent event) {
        if (!enabled()) return;
        String profile = name().toLowerCase(Locale.ROOT);
        event.addPackFinders(Identifier.fromNamespaceAndPath(Mineralogy.ID, "gtoceum/" + profile),
                PackType.SERVER_DATA, Component.translatable("pack.gregtech_mineralogy." + profile),
                PackSource.BUILT_IN, true, Pack.Position.TOP);
    }
}
