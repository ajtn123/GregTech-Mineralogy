// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy.gto;

import cc.aoii.mineralogy.MineralCatalog;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.List;

/** Only these planets and Alfheim have their own ore prefixes. Barnarda C uses GT's ordinary stone prefix. */
public final class HostMaterials {
    private HostMaterials() {}

    /** Planetary prefix IDs come from the configured hosts. Barnarda C uses ordinary stone. */
    public static boolean hasPrefix(String layer) {
        return MineralCatalog.manages(layer + "_stone");
    }

    public static List<Material> resolve(String layer) {
        String host = layer.equals("alfheim") ? "living_rock" : layer + "_stone";
        return MineralCatalog.ores(host).stream().sorted()
                .map(name -> ResourceKey.create(GTRegistries.Keys.MATERIAL, Identifier.parse(name)))
                .map(GTRegistries.MATERIALS::getValueOrThrow)
                .toList();
    }
}
