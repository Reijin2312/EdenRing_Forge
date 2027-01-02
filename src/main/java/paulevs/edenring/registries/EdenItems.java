package paulevs.edenring.registries;

import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.SimpleTier;
import org.betterx.wover.item.api.armor.CustomArmorMaterial;
import net.minecraft.sounds.SoundEvents;
import org.betterx.bclib.items.ModelProviderItem;
import org.betterx.wover.item.api.ItemRegistry;
import paulevs.edenring.EdenRing;
import paulevs.edenring.items.AstralliumItem;
import paulevs.edenring.items.EdenPaintingItem;
import paulevs.edenring.items.GuideBookItem;

public class EdenItems {
	public static final ItemRegistry REGISTRY = ItemRegistry.forMod(EdenRing.C);
	
	public static final Item GUIDE_BOOK = register("guide_book", new GuideBookItem(REGISTRY.createDefaultItemSettings().stacksTo(16)));
	public static final Item LIMPHIUM_LEAF = register("limphium_leaf", new ModelProviderItem(REGISTRY.createDefaultItemSettings()));
	public static final Item LIMPHIUM_LEAF_DRYED = register("limphium_leaf_dryed", new ModelProviderItem(REGISTRY.createDefaultItemSettings()));
	public static final Item LIMPHIUM_PAINTING = register("limphium_painting", new EdenPaintingItem(EdenEntities.LIMPHIUM_PAINTING, REGISTRY.createDefaultItemSettings()));
	public static final Item ASTRALLIUM = register("astrallium", new AstralliumItem(REGISTRY.createDefaultItemSettings()));
	public static final Item ASTRALLIUM_INGOT = register("astrallium_ingot", new ModelProviderItem(REGISTRY.createDefaultItemSettings()));

	
    private static final Tier TOOLS = new SimpleTier(BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
            1792, 9.0F, 3.0F, 18, () -> Ingredient.of(ASTRALLIUM_INGOT));

    private static final net.minecraft.core.Holder<ArmorMaterial> ARMOR = CustomArmorMaterial
            .start(EdenRing.makeID("astrallium"))
            .defense(3, 6, 8, 3, 20)
            .enchantmentValue(20)
            .equipSound(SoundEvents.ARMOR_EQUIP_DIAMOND)
            .toughness(2.5F)
            .knockbackResistance(0.1F)
            .repairIngredientSupplier(() -> Ingredient.of(ASTRALLIUM_INGOT))
            .buildAndRegister();

    private static ArmorItem armor(ArmorItem.Type type) {
        return new ArmorItem(ARMOR, type, REGISTRY.createDefaultItemSettings().durability(type.getDurability(34)));
    }

    public static final Item ASTRALLIUM_SWORD = register("astrallium_sword", new SwordItem(TOOLS, REGISTRY.createDefaultItemSettings()
            .attributes(SwordItem.createAttributes(TOOLS, 3F, -2.4F))));
    public static final Item ASTRALLIUM_PICKAXE = register("astrallium_pickaxe", new PickaxeItem(TOOLS, REGISTRY.createDefaultItemSettings()
            .attributes(PickaxeItem.createAttributes(TOOLS, 1F, -2.8F))));
    public static final Item ASTRALLIUM_AXE = register("astrallium_axe", new AxeItem(TOOLS, REGISTRY.createDefaultItemSettings()
            .attributes(AxeItem.createAttributes(TOOLS, 5F, -3F))));
    public static final Item ASTRALLIUM_HOE = register("astrallium_hoe", new HoeItem(TOOLS, REGISTRY.createDefaultItemSettings()
            .attributes(HoeItem.createAttributes(TOOLS, -2F, -1F))));
    public static final Item ASTRALLIUM_SHOVEL = register("astrallium_shovel", new ShovelItem(TOOLS, REGISTRY.createDefaultItemSettings()
            .attributes(ShovelItem.createAttributes(TOOLS, 1.5F, -3F))));
    public static final Item ASTRALLIUM_HELMET = register("astrallium_helmet", armor(ArmorItem.Type.HELMET));
    public static final Item ASTRALLIUM_CHESTPLATE = register("astrallium_chestplate", armor(ArmorItem.Type.CHESTPLATE));
    public static final Item ASTRALLIUM_LEGGINGS = register("astrallium_leggings", armor(ArmorItem.Type.LEGGINGS));
    public static final Item ASTRALLIUM_BOOTS = register("astrallium_boots", armor(ArmorItem.Type.BOOTS));

	public static void init() {
		// Loading this class registers the items above.
	}

	private static Item register(String name, Item item) {
		REGISTRY.register(name, item);
		return item;
	}

	public static ItemRegistry getItemRegistry() {
		return REGISTRY;
	}
}
