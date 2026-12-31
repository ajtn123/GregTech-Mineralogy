// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.common.data.GTItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import static com.gregtechceu.gtceu.utils.FormattingUtil.formatNumbers;

@EventBusSubscriber(modid = Mineralogy.ID, value = Dist.CLIENT)
public final class MineralTooltips {
    private MineralTooltips() {}

    @SubscribeEvent
    public static void mineral(ItemTooltipEvent event) {
        if (event.getItemStack().is(GTItems.BLACKLIGHT.get())) {
            event.getToolTip().add(Component.translatable("mineralogy.uv.hint").withStyle(ChatFormatting.LIGHT_PURPLE));
            return;
        }
        var entry = ChemicalHelper.getMaterialEntry(event.getItemStack().getItem());
        if (entry == null) return;
        var material = entry.material();
        var info = MineralCatalog.entry(material);
        if (info == null) return;
        var lines = event.getToolTip();
        for (var place : MineralCatalog.pockets(material)) {
            var vein = Component.translatable("ore_vein." + Mineralogy.ID + "." + place.vein());
            lines.add(Component.translatable("mineralogy.collectible", vein, formatNumbers(place.oneIn()))
                    .withStyle(ChatFormatting.LIGHT_PURPLE));
        }
        if (info.parent() != null) {
            var parent = GTRegistries.MATERIALS.getValue(Identifier.parse(info.parent()));
            if (parent != null) {
                lines.add(Component.translatable("mineralogy.variety", parent.getLocalizedOreName())
                        .withStyle(ChatFormatting.GRAY));
            }
            var processing = material.getProcessingMaterial();
            if (processing != material) {
                lines.add(Component.translatable("mineralogy.refines", TagPrefix.dust.value().getLocalizedName(processing))
                        .withStyle(ChatFormatting.DARK_AQUA));
            }
        } else if (MineralCatalog.isSpecimen(material) && !info.kind().equals("species")) {
            lines.add(Component.translatable("mineralogy.kind." + info.kind()).withStyle(ChatFormatting.GRAY));
        }
    }
}
