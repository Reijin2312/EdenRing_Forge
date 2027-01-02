package paulevs.edenring.registries;

import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.equipment.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import org.betterx.bclib.api.v2.ComposterAPI;
import org.betterx.bclib.items.ModelProviderItem;
import org.betterx.wover.item.api.ItemRegistry;
import paulevs.edenring.EdenRing;
import paulevs.edenring.items.AstralliumItem;
import paulevs.edenring.items.EdenPaintingItem;
import paulevs.edenring.items.GuideBookItem;

public class EdenItems {
	public static final ItemRegistry REGISTRY = ItemRegistry.forMod(EdenRing.C);
	
	public static final Item GUIDE_BOOK = register("guide_book", new GuideBookItem(settings("guide_book").stacksTo(16)));
	public static final Item LIMPHIUM_LEAF = register("limphium_leaf", new ModelProviderItem(settings("limphium_leaf")));
	public static final Item LIMPHIUM_LEAF_DRYED = register("limphium_leaf_dryed", new ModelProviderItem(settings("limphium_leaf_dryed")));
	public static final Item LIMPHIUM_PAINTING = register("limphium_painting", new EdenPaintingItem(EdenEntities.LIMPHIUM_PAINTING, settings("limphium_painting")));
	public static final Item ASTRALLIUM = register("astrallium", new AstralliumItem(settings("astrallium")));
	public static final Item ASTRALLIUM_INGOT = register("astrallium_ingot", new ModelProviderItem(settings("astrallium_ingot")));

	
    private static final net.minecraft.tags.TagKey<Item> REPAIR = net.minecraft.tags.TagKey.create(
            Registries.ITEM, EdenRing.makeID("repairs_astrallium"));
    private static final ToolMaterial TOOLS = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL,
            1792, 9.0F, 3.0F, 18, REPAIR);
    private static final ArmorMaterial ARMOR = new ArmorMaterial(34, java.util.Map.of(
            ArmorType.HELMET, 3, ArmorType.CHESTPLATE, 8, ArmorType.LEGGINGS, 6, ArmorType.BOOTS, 3),
            20, SoundEvents.ARMOR_EQUIP_DIAMOND, 2.5F, 0.1F, REPAIR,
            ResourceKey.create(EquipmentAssets.ROOT_ID, EdenRing.makeID("astrallium")));

    private static Item.Properties settings(String name) {
        return REGISTRY.createDefaultItemSettings().setId(ResourceKey.create(Registries.ITEM, EdenRing.makeID(name)));
    }

    public static final Item ASTRALLIUM_SWORD = register("astrallium_sword", new Item(settings("astrallium_sword").sword(TOOLS, 3F, -2.4F)));
    public static final Item ASTRALLIUM_PICKAXE = register("astrallium_pickaxe", new Item(settings("astrallium_pickaxe").pickaxe(TOOLS, 1F, -2.8F)));
    public static final Item ASTRALLIUM_AXE = register("astrallium_axe", new Item(settings("astrallium_axe").axe(TOOLS, 5F, -3F)));
    public static final Item ASTRALLIUM_HOE = register("astrallium_hoe", new Item(settings("astrallium_hoe").hoe(TOOLS, -2F, -1F)));
    public static final Item ASTRALLIUM_SHOVEL = register("astrallium_shovel", new Item(settings("astrallium_shovel").shovel(TOOLS, 1.5F, -3F)));
    public static final Item ASTRALLIUM_HELMET = register("astrallium_helmet", new Item(settings("astrallium_helmet").humanoidArmor(ARMOR, ArmorType.HELMET)));
    public static final Item ASTRALLIUM_CHESTPLATE = register("astrallium_chestplate", new Item(settings("astrallium_chestplate").humanoidArmor(ARMOR, ArmorType.CHESTPLATE)));
    public static final Item ASTRALLIUM_LEGGINGS = register("astrallium_leggings", new Item(settings("astrallium_leggings").humanoidArmor(ARMOR, ArmorType.LEGGINGS)));
    public static final Item ASTRALLIUM_BOOTS = register("astrallium_boots", new Item(settings("astrallium_boots").humanoidArmor(ARMOR, ArmorType.BOOTS)));

	public static void init() {
		ComposterAPI.allowCompost(0.3F, LIMPHIUM_LEAF);
		ComposterAPI.allowCompost(0.3F, LIMPHIUM_LEAF_DRYED);
	}

	private static Item register(String name, Item item) {
		REGISTRY.register(name, item);
		return item;
	}

	public static ItemRegistry getItemRegistry() {
		return REGISTRY;
	}
}
