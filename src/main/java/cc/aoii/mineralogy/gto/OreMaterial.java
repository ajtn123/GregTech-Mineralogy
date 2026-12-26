// SPDX-License-Identifier: LGPL-3.0-only
// Ore properties adapted from GregTech Odyssey's GTOCore-Main at 4c4e354d (MagicMaterial.java and MaterialA.java).
// Registry keys, deferred GT8 builders and pack bindings by GregTech Mineralogy contributors. See NOTICE.md.
package cc.aoii.mineralogy.gto;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.Element;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.MaterialBuilder;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlag;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.ToolProperty;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.registry.GTRegistries;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Rarity;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.function.BiFunction;
import java.util.function.Supplier;

import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialIconSet.*;
import static com.gregtechceu.gtceu.api.data.chemical.material.properties.BlastProperty.GasTier.*;
import static com.gregtechceu.gtceu.common.data.GTMaterials.*;

/** Optional pack ores. The caller supplies its own Registrate so existing material and block IDs stay intact. */
public enum OreMaterial {
    // BEGIN port-mineralogy
    PERDITIO_CRYSTAL((b, inputs) -> b
                .flags(MAGICAL)
                .ore(true)
                .color(0x2b2d30)
                .iconSet(BRIGHT)
                .formula("?", false)),

    GNOME_CRYSTAL((b, inputs) -> b
                .flags(MAGICAL)
                .ore(true)
                .oreByproducts(inputs.material("perditio_crystal"))
                .color(0xb7835b)
                .iconSet(BRIGHT)
                .formula("?", false)),

    SYLPH_CRYSTAL((b, inputs) -> b
                .flags(MAGICAL)
                .ore(true)
                .oreByproducts(inputs.material("perditio_crystal"))
                .color(0x13e841)
                .iconSet(BRIGHT)
                .formula("?", false)),

    UNDINE_CRYSTAL((b, inputs) -> b
                .flags(MAGICAL)
                .ore(true)
                .oreByproducts(inputs.material("perditio_crystal"))
                .color(0x0099ff)
                .iconSet(BRIGHT)
                .formula("?", false)),

    SALAMANDER_CRYSTAL((b, inputs) -> b
                .flags(MAGICAL)
                .ore(true)
                .oreByproducts(inputs.material("perditio_crystal"))
                .color(0xd90000)
                .iconSet(BRIGHT)
                .formula("?", false)),

    NETHER_EMBER(Rarity.UNCOMMON, 0, (b, inputs) -> b
                .flags(MAGICAL)
                .color(0xeeeeee)
                .ore()
                .iconSet(BRIGHT)),

    MANA_DIAMOND((b, inputs) -> b
                .flags(MAGICAL)
                .gem()
                .ore()
                .components(GTMaterials.Diamond, 1)
                .flags(DISABLE_DECOMPOSITION)
                .color(0x00daef)
                .secondaryColor(0xa0f8ff)
                .iconSet(BRIGHT)
                .formula("*Ma*C")),

    DRAGONSTONE((b, inputs) -> b
                .flags(MAGICAL)
                .gem()
                .ore()
                .components(GTMaterials.SiliconDioxide, 2)
                .flags(DISABLE_DECOMPOSITION)
                .color(0xbb0067)
                .iconSet(BRIGHT)
                .formula("*Em*4(SiO2)2")),

    SOURCEGEM((b, inputs) -> b
                .flags(MAGICAL)
                .gem()
                .ore()
                .components(GTMaterials.SiliconDioxide, 2)
                .flags(DISABLE_DECOMPOSITION)
                .color(0xca65fc)
                .iconSet(BRIGHT)
                .formula("*Ma*2(SiO2)2")),

    INFUSED_GOLD((b, inputs) -> b
                .flags(MAGICAL)
                .ingot()
                .ore()
                .color(0xf9f328)
                .iconSet(DULL)
                .flags(GENERATE_PLATE, GENERATE_FRAME, GENERATE_BOLT_SCREW)
                .formula("Au?", false)),

    THAUMIUM((b, inputs) -> b
                .flags(MAGICAL)
                .ingot()
                .fluid()
                .ore()
                .components(inputs.material("infused_gold"), 1)
                .color(0x8153a9)
                .iconSet(DULL)
                .blastTemp(1000, LOW, GTValues.VA[GTValues.LV], 100)
                .flags(DISABLE_DECOMPOSITION, GENERATE_FRAME, GENERATE_PLATE, GENERATE_ROD, inputs.nanites())),

    MANASTEEL((b, inputs) -> b
                .flags(MAGICAL)
                .ingot()
                .fluid()
                .ore()
                .element(inputs.element("manasteel"))
                .flags(inputs.curvedPlate(), GENERATE_FRAME, GENERATE_LONG_ROD, GENERATE_FOIL, GENERATE_GEAR, GENERATE_BOLT_SCREW)
                .color(0x3396fe)
                .blastTemp(1700, LOW)
                .secondaryColor(0x2e56d7)
                .iconSet(BRIGHT)
                .toolStats(ToolProperty.Builder.of(2.0F, 6, 2500, 3, GTToolType.SWORD, GTToolType.PICKAXE, GTToolType.SHOVEL, GTToolType.AXE, GTToolType.HOE, GTToolType.MINING_HAMMER, GTToolType.SPADE, GTToolType.SAW, GTToolType.HARD_HAMMER, GTToolType.WRENCH, GTToolType.FILE, GTToolType.CROWBAR, GTToolType.SCREWDRIVER, GTToolType.WIRE_CUTTER, GTToolType.SCYTHE, GTToolType.KNIFE, GTToolType.BUTCHERY_KNIFE, GTToolType.DRILL_LV, GTToolType.DRILL_MV, GTToolType.DRILL_HV, GTToolType.DRILL_EV, GTToolType.DRILL_IV, GTToolType.CHAINSAW_LV, GTToolType.WRENCH_LV, GTToolType.WRENCH_HV, GTToolType.WRENCH_IV, GTToolType.BUZZSAW_LV, GTToolType.SCREWDRIVER_LV, GTToolType.WIRE_CUTTER_LV, GTToolType.WIRE_CUTTER_HV, GTToolType.WIRE_CUTTER_IV).build())
                .rotorStats(160, 130, 5.0f, 400)),

    ELEMENTIUM((b, inputs) -> b
                .flags(MAGICAL)
                .ingot()
                .fluid()
                .ore()
                .flags(inputs.curvedPlate(), GENERATE_FRAME, GENERATE_LONG_ROD, GENERATE_FOIL, GENERATE_GEAR, GENERATE_BOLT_SCREW)
                .element(inputs.element("elementium"))
                .blastTemp(3400, LOW)
                .color(0xf766a7)
                .secondaryColor(0xf768d4)
                .iconSet(BRIGHT)
                .toolStats(ToolProperty.Builder.of(6.0F, 7, 8000, 5, GTToolType.SWORD, GTToolType.PICKAXE, GTToolType.SHOVEL, GTToolType.AXE, GTToolType.HOE, GTToolType.MINING_HAMMER, GTToolType.SPADE, GTToolType.SAW, GTToolType.HARD_HAMMER, GTToolType.WRENCH, GTToolType.FILE, GTToolType.CROWBAR, GTToolType.SCREWDRIVER, GTToolType.WIRE_CUTTER, GTToolType.SCYTHE, GTToolType.KNIFE, GTToolType.BUTCHERY_KNIFE, GTToolType.DRILL_LV, GTToolType.DRILL_MV, GTToolType.DRILL_HV, GTToolType.DRILL_EV, GTToolType.DRILL_IV, GTToolType.CHAINSAW_LV, GTToolType.WRENCH_LV, GTToolType.WRENCH_HV, GTToolType.WRENCH_IV, GTToolType.BUZZSAW_LV, GTToolType.SCREWDRIVER_LV, GTToolType.WIRE_CUTTER_LV, GTToolType.WIRE_CUTTER_HV, GTToolType.WIRE_CUTTER_IV).build())
                .rotorStats(200, 150, 7.0f, 1600)),

    GAIA_CORE(Rarity.RARE, 0, (b, inputs) -> b
                .flags(MAGICAL)
                .color(0x888888)
                .ore()),

    ORIGIN_CORE_CRYSTAL((b, inputs) -> b
                .flags(MAGICAL)
                .ore(true)
                .gem()
                .color(0xF2E8C6)
                .iconSet(OPAL)
                .flags(inputs.disableGemRecipes(), GENERATE_PLATE, EXCLUDE_PLATE_COMPRESSOR_RECIPE)
                .formula("\uD83C\uDF00 \uD83C\uDF31 \uD83C\uDF33", false)),

    STAR_BLOOD_CRYSTAL((b, inputs) -> b
                .flags(MAGICAL)
                .ore(true)
                .gem()
                .color(0x7B68EE)
                .iconSet(OPAL)
                .flags(inputs.disableGemRecipes(), GENERATE_PLATE, EXCLUDE_PLATE_COMPRESSOR_RECIPE)
                .formula("\uD83D\uDCAB \uD83E\uDE78 ⚖️", false)),

    SOUL_JADE_CRYSTAL((b, inputs) -> b
                .flags(MAGICAL)
                .ore(true)
                .gem()
                .color(0xB19CD9)
                .iconSet(OPAL)
                .flags(inputs.disableGemRecipes(), GENERATE_PLATE, EXCLUDE_PLATE_COMPRESSOR_RECIPE)
                .formula("\uD83D\uDCA0 \uD83D\uDD2E \uD83C\uDF0C", false)),

    REMNANT_SPIRIT_STONE((b, inputs) -> b
                .flags(MAGICAL)
                .ore(true)
                .gem()
                .color(0x4F4F4F)
                .iconSet(OPAL)
                .flags(inputs.disableGemRecipes(), GENERATE_PLATE, EXCLUDE_PLATE_COMPRESSOR_RECIPE)
                .formula("\uD83D\uDC80 ⚰️ ⚜️", false)),

    DESH((b, inputs) -> b
                .ingot()
                .ore()
                .element(inputs.element("desh"))
                .color(0xf2a057)
                .iconSet(METALLIC)
                .flags(NO_SMELTING, NO_ORE_SMELTING, GENERATE_DENSE)),

    OSTRUM((b, inputs) -> b
                .ingot()
                .ore()
                .element(inputs.element("ostrum"))
                .color(0xe5939b)
                .iconSet(METALLIC)
                .flags(NO_SMELTING, NO_ORE_SMELTING, GENERATE_DENSE)
                .toolStats(ToolProperty.Builder.of(60, 80, 12288, 6, new GTToolType[0] /* GTO: VAJRA_EV */).magnetic().build())),

    CALORITE((b, inputs) -> b
                .ingot()
                .ore()
                .element(inputs.element("calorite"))
                .color(0xe65757)
                .iconSet(METALLIC)
                .flags(NO_SMELTING, NO_ORE_SMELTING, GENERATE_DENSE)),

    ALIEN_ALGAE((b, inputs) -> b
                .ore()
                .oreByproducts(Paper, Agar)
                .color(0x808000)
                .iconSet(WOOD)),

    BLOODSTONE((b, inputs) -> b
                .ore()
                .oreByproducts(Deepslate, Redstone)
                .color(0xd80036)
                .iconSet(QUARTZ)),

    CELESTINE((b, inputs) -> b
                .ore()
                .color(0x3c4899)
                .components(Strontium, 1, Sulfur, 1, Oxygen, 4)
                .iconSet(EMERALD)
                .flags(DISABLE_DECOMPOSITION)),

    ZIRCON((b, inputs) -> b
                .ore()
                .color(0xde953c)
                .iconSet(EMERALD)
                .formula("ZrSiO₄", false)),

    JASPER((b, inputs) -> b
                .gem()
                .ore()
                .oreByproducts(Talc, Boron)
                .color(0xc85050)
                .iconSet(EMERALD)
                .formula("?", false)),

    VIBRANIUM((b, inputs) -> b
                .ingot()
                .fluid()
                .plasma()
                .ore()
                .oreByproducts(Plutonium239, Plutonium241)
                .blastTemp(18500, HIGHER)
                .element(inputs.element("vibranium"))
                .color(0xff0000)
                .iconSet(METALLIC)
                .flags(inputs.nanites(), GENERATE_ROTOR, GENERATE_FRAME)),

    MITHRIL((b, inputs) -> b
                .ingot()
                .fluid()
                .plasma()
                .ore()
                .oreByproducts(Actinium, Technetium)
                .blastTemp(14800, HIGHER)
                .element(inputs.element("mithril"))
                .color(0x4da6ff)
                .iconSet(METALLIC)
                .flags(GENERATE_PLATE, GENERATE_SPRING, GENERATE_FRAME, GENERATE_SPRING_SMALL)
                .cableProperties(GTValues.V[GTValues.UEV], 2, 64)),

    ORICHALCUM((b, inputs) -> b
                .ingot()
                .fluid()
                .plasma()
                .ore()
                .blastTemp(15300, HIGHER)
                .element(inputs.element("orichalcum"))
                .color(0xff78c9)
                .iconSet(METALLIC)
                .flags(inputs.component(), inputs.nanites(), GENERATE_ROUND, GENERATE_ROTOR, GENERATE_GEAR,
                        GENERATE_SMALL_GEAR, GENERATE_LONG_ROD)),

    ENDERIUM(Rarity.RARE, 0, (b, inputs) -> b
                .ingot()
                .fluid()
                .plasma()
                .ore()
                .radioactiveHazard(10)
                .fluidPipeProperties(100000, 100000, true, true, true, true)
                .oreByproducts(Endstone, EnderPearl)
                .blastTemp(16800, HIGHER)
                .element(inputs.element("enderium"))
                .color(0x75ede2)
                .iconSet(inputs.enderite())
                .flags(inputs.nanites(), GENERATE_FINE_WIRE)
                .toolStats(ToolProperty.Builder.of(1000, 3000, 100, 6, new GTToolType[0] /* GTO: VAJRA_IV */).magnetic().unbreakable().build())),

    URUIUM((b, inputs) -> b
                .ingot()
                .fluid()
                .ore()
                .radioactiveHazard(10)
                .oreByproducts(Europium, inputs.material("etrium"))
                .blastTemp(14600, HIGHER, GTValues.VA[GTValues.UIV], 1200)
                .element(inputs.element("uruium"))
                .color(0x87ceeb)
                .flags(inputs.nanites())
                .iconSet(METALLIC)
                .cableProperties(Integer.MAX_VALUE, 16, 536870912)),

    ADAMANTINE_COMPOUNDS((b, inputs) -> b
                .ore()
                .color(0xdaa520)
                .components(inputs.material("adamantine"), 1, Concrete, 1)
                .iconSet(DULL)
                .flags(DISABLE_DECOMPOSITION)),

    TRINIUM_COMPOUND((b, inputs) -> b
                .dust()
                .ore()
                .components(Trinium, 3, Actinium, 3, Selenium, 4, Astatine, 4)
                .color(0x675989).iconSet(BRIGHT)
                .flags(DISABLE_DECOMPOSITION)),

    FORCE((b, inputs) -> b
                .dust()
                .fluid()
                .ore()
                .oreByproducts(Lanthanum)
                .color(0xdede00)
                .iconSet(BRIGHT)),

    TARTARITE(null, 24000, (b, inputs) -> b
                .dust()
                .fluid()
                .ore()
                .oreByproducts(Americium)
                .color(0xd36232)
                .iconSet(BRIGHT)),

    RARE_EARTH_METAL((b, inputs) -> b
                .dust()
                .ore()
                .oreByproducts(RareEarth, Monazite)
                .color(0x737373)
                .iconSet(METALLIC)
                .formula("?", false));
    // END port-mineralogy

    /** Resolve holders from the caller's deferred registrations, including other ores in this catalog. */
    public record Inputs(GTRegistrate owner, Holder<MaterialIconSet> enderite, MaterialFlag nanites,
                         MaterialFlag curvedPlate, MaterialFlag component, MaterialFlag disableGemRecipes) {
        private Holder<Element> element(String name) {
            return owner.get(name, GTRegistries.Keys.ELEMENT);
        }

        private Holder<Material> material(String name) {
            return owner.get(name, GTRegistries.Keys.MATERIAL);
        }
    }

    private final BiFunction<MaterialBuilder, Inputs, MaterialBuilder> definition;
    private final @Nullable Rarity rarity;
    private final int temperature;

    OreMaterial(BiFunction<MaterialBuilder, Inputs, MaterialBuilder> definition) {
        this(null, 0, definition);
    }

    OreMaterial(@Nullable Rarity rarity, int temperature, BiFunction<MaterialBuilder, Inputs, MaterialBuilder> definition) {
        this.definition = definition;
        this.rarity = rarity;
        this.temperature = temperature;
    }

    public String path() {
        return name().toLowerCase(Locale.ROOT);
    }

    public @Nullable Rarity rarity() {
        return rarity;
    }

    /** Zero leaves the pack's temperature override unset. */
    public int temperature() {
        return temperature;
    }

    /** Declare in the pack's normal order. Tool types and material references are only safe in the callback. */
    public MaterialRegistryEntry register(GTRegistrate registrate, Supplier<Inputs> inputs) {
        return registrate.material(path(), builder -> definition.apply(builder, inputs.get()));
    }
}
