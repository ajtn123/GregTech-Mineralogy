// SPDX-License-Identifier: LGPL-3.0-only
package cc.aoii.mineralogy;

import com.gregtechceu.gtceu.api.block.OreBlock;
import com.gregtechceu.gtceu.common.data.GTItems;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** A short test on the exposed face. No persistent lighting, neighboring chunk reads or inventory changes. */
@EventBusSubscriber(modid = Mineralogy.ID)
public final class Blacklight {
    private Blacklight() {}

    @SubscribeEvent
    public static void testOre(PlayerInteractEvent.RightClickBlock event) {
        if (!event.getItemStack().is(GTItems.BLACKLIGHT.get())) return;
        var pos = event.getPos();
        if (!(event.getLevel().getBlockState(pos).getBlock() instanceof OreBlock ore)) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (!(event.getLevel() instanceof ServerLevel level)) return;

        var name = ore.material.getLocalizedOreName();
        int color;
        String reaction;
        switch (ore.material.getResourceLocation().toString()) {
            case "gregtech_mineralogy:willemite" -> {
                color = 0x67ff48;
                reaction = "green";
            }
            case "gtceu:calcite" -> {
                color = 0xff6334;
                reaction = "orange_red";
            }
            case "gregtech_mineralogy:fluorite" -> {
                color = 0xa08aff;
                reaction = "violet";
            }
            default -> {
                event.getEntity().sendOverlayMessage(Component.translatable("mineralogy.uv.none", name));
                return;
            }
        }
        event.getEntity().sendOverlayMessage(Component.translatable("mineralogy.uv." + reaction, name).withColor(color));
        var face = event.getHitVec().getDirection();
        var center = pos.getCenter();
        level.sendParticles(new DustParticleOptions(color, 1.15f),
                center.x + 0.58 * face.getStepX(), center.y + 0.58 * face.getStepY(),
                center.z + 0.58 * face.getStepZ(), 18, 0.18, 0.18, 0.18, 0.01);
    }
}
