package dev.voidguillotine;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.mojang.serialization.Codec;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModContent {
	private static final List<Item> TAB = new ArrayList<>();

	public static final DataComponentType<Long> OVERLOAD_UNTIL = time("overload_until");
	public static final DataComponentType<Long> AWAY_UNTIL = time("away_until");
	public static final DataComponentType<Long> RETURNED_AT = time("returned_at");

	// ---- sounds
	public static final SoundEvent THROW = sound("throw");
	public static final SoundEvent IMPACT = sound("impact");
	public static final SoundEvent CATCH = sound("catch");
	public static final SoundEvent OVERLOAD = sound("overload");
	public static final SoundEvent POWERDOWN = sound("powerdown");
	public static final SoundEvent HUM = sound("hum");
	public static final SoundEvent DASH = sound("dash");
	public static final SoundEvent RUPTURE = sound("rupture");
	public static final SoundEvent SWEEP = sound("sweep");
	public static final SoundEvent ORB = sound("orb");
	public static final SoundEvent BLOCK_SHARD = sound("block_shard");
	public static final SoundEvent REGEN = sound("regen");
	public static final SoundEvent ROAR = sound("roar");
	public static final SoundEvent TELEPORT = sound("teleport");
	public static final SoundEvent SPIKE = sound("spike");
	public static final SoundEvent SINGULARITY = sound("singularity");
	public static final SoundEvent SLAM = sound("slam");
	public static final SoundEvent DEATH = sound("death");
	public static final SoundEvent MUSIC_BOSS = sound("music_boss");
	public static final SoundEvent MUSIC_ENRAGED = sound("music_enraged");

	// ---- particles
	public static final SimpleParticleType SPARK = particle("void_spark");
	public static final SimpleParticleType RUNE = particle("void_rune");

	// ---- materials
	public static final Item RAW_VOID = item("raw_void", Item::new, new Item.Properties().fireResistant());
	public static final Item VOID_CRYSTAL = item("void_crystal", Item::new, new Item.Properties().fireResistant());
	public static final Item VOID_ALLOY = item("void_alloy_ingot", Item::new, new Item.Properties().fireResistant().rarity(Rarity.UNCOMMON));
	public static final Item WARDEN_CORE = item("warden_core", Item::new, new Item.Properties().fireResistant().rarity(Rarity.RARE));
	public static final Item EXECUTIONER_CORE = item("executioner_core", Item::new, new Item.Properties().fireResistant().rarity(Rarity.EPIC));

	// ---- weapons
	public static final Item BLADE = item("void_blade", VoidBladeItem::new,
			lore(new Item.Properties().sword(ToolMaterial.NETHERITE, 3.0F, -2.0F).fireResistant().rarity(Rarity.RARE), "void_blade"));
	public static final Item GUILLOTINE = item("void_guillotine", VoidGuillotineItem::new,
			lore(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC).enchantable(15), "void_guillotine"));
	public static final Item ORBIT = item("void_orbit", VoidOrbitItem::new,
			lore(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC), "void_orbit"));
	public static final Item SCYTHE = item("rift_scythe", RiftScytheItem::new,
			lore(new Item.Properties().sword(ToolMaterial.NETHERITE, 5.0F, -3.0F).fireResistant().rarity(Rarity.EPIC), "rift_scythe"));
	public static final Item STAFF = item("singularity_staff", SingularityStaffItem::new,
			lore(new Item.Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC), "singularity_staff"));
	public static final Item SIGIL = item("void_sigil", VoidSigilItem::new,
			lore(new Item.Properties().stacksTo(16).rarity(Rarity.RARE), "void_sigil"));
	/** Display-only item for the flying Guillotine blade. Not in the creative tab. */
	public static final Item CRESCENT = register("guillotine_crescent", Item::new, new Item.Properties().stacksTo(1));

	// ---- blocks
	public static final Block VOID_ORE = block("void_ore", p -> new DropExperienceBlock(UniformInt.of(3, 7), p),
			stone(4.5F).lightLevel(s -> 4));
	public static final Block CRYSTAL_CLUSTER = block("void_crystal_cluster", p -> new AmethystClusterBlock(9.0F, 10.0F, p),
			BlockBehaviour.Properties.of().strength(1.5F).noOcclusion().sound(SoundType.AMETHYST_CLUSTER).lightLevel(s -> 9));
	public static final Block CRYSTAL_BLOCK = block("void_crystal_block", Block::new,
			BlockBehaviour.Properties.of().strength(1.5F).sound(SoundType.AMETHYST).lightLevel(s -> 12));
	public static final Block ALLOY_BLOCK = block("void_alloy_block", Block::new, stone(25.0F).sound(SoundType.NETHERITE_BLOCK));
	public static final Block VOID_STONE = block("void_stone", Block::new, stone(3.0F));
	public static final Block BRICKS = block("void_bricks", Block::new, stone(3.0F));
	public static final Block CHISELED = block("chiseled_void_bricks", Block::new, stone(3.0F).lightLevel(s -> 7));
	public static final Block PILLAR = block("void_pillar", RotatedPillarBlock::new, stone(3.0F));
	public static final Block STAIRS = block("void_brick_stairs", p -> new StairBlock(BRICKS.defaultBlockState(), p), stone(3.0F));
	public static final Block SLAB = block("void_brick_slab", SlabBlock::new, stone(3.0F));
	public static final Block WALL = block("void_brick_wall", WallBlock::new, stone(3.0F));
	public static final Block LANTERN = block("void_lantern", LanternBlock::new,
			stone(3.5F).noOcclusion().sound(SoundType.LANTERN).lightLevel(s -> 15));
	public static final Block ALTAR = block("void_altar", Block::new, stone(30.0F).lightLevel(s -> 10));

	// ---- entities
	public static final EntityType<VoidBladeEntity> BLADE_ENTITY = entity("void_blade",
			EntityType.Builder.<VoidBladeEntity>of(VoidBladeEntity::new, MobCategory.MISC)
					.sized(1.4F, 0.5F).clientTrackingRange(8).updateInterval(1).noSave().noSummon());
	public static final EntityType<ExecutionerEntity> EXECUTIONER = entity("void_executioner",
			EntityType.Builder.<ExecutionerEntity>of(ExecutionerEntity::new, MobCategory.MONSTER)
					.sized(1.5F, 4.0F).fireImmune().clientTrackingRange(10));
	public static final EntityType<RiftWardenEntity> WARDEN = entity("rift_warden",
			EntityType.Builder.<RiftWardenEntity>of(RiftWardenEntity::new, MobCategory.MONSTER)
					.sized(1.6F, 2.8F).fireImmune().clientTrackingRange(8));
	public static final EntityType<VoidBoltEntity> BOLT = entity("void_bolt",
			EntityType.Builder.<VoidBoltEntity>of(VoidBoltEntity::new, MobCategory.MISC)
					.sized(0.4F, 0.4F).clientTrackingRange(8).updateInterval(1).noSave().noSummon());
	public static final EntityType<VoidSpikeEntity> SPIKE_ENTITY = entity("void_spike",
			EntityType.Builder.<VoidSpikeEntity>of(VoidSpikeEntity::new, MobCategory.MISC)
					.sized(0.8F, 2.0F).clientTrackingRange(8).noSave().noSummon());
	public static final EntityType<SingularityEntity> SINGULARITY_ENTITY = entity("singularity",
			EntityType.Builder.<SingularityEntity>of(SingularityEntity::new, MobCategory.MISC)
					.sized(1.0F, 1.0F).clientTrackingRange(8).updateInterval(2).noSave().noSummon());
	public static final EntityType<OrbitEntity> ORBIT_ENTITY = entity("orbit",
			EntityType.Builder.<OrbitEntity>of(OrbitEntity::new, MobCategory.MISC)
					.sized(3.0F, 2.0F).clientTrackingRange(8).updateInterval(20).noSave().noSummon());

	public static final ResourceKey<Enchantment> EVENT_HORIZON =
			ResourceKey.create(Registries.ENCHANTMENT, VoidGuillotine.id("event_horizon"));

	static {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, VoidGuillotine.id("void"), FabricCreativeModeTab.builder()
				.title(Component.translatable("itemGroup.voidguillotine"))
				.icon(() -> new ItemStack(GUILLOTINE))
				.displayItems((context, entries) -> TAB.forEach(entries::accept))
				.build());
	}

	private static BlockBehaviour.Properties stone(float strength) {
		return BlockBehaviour.Properties.of().strength(strength, Math.max(6.0F, strength * 4)).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE);
	}

	private static Item.Properties lore(Item.Properties p, String name) {
		return p.component(DataComponents.LORE, new ItemLore(List.of(
				Component.translatable("item.voidguillotine." + name + ".lore1"),
				Component.translatable("item.voidguillotine." + name + ".lore2"))));
	}

	private static DataComponentType<Long> time(String name) {
		return Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, VoidGuillotine.id(name),
				DataComponentType.<Long>builder().persistent(Codec.LONG).networkSynchronized(ByteBufCodecs.VAR_LONG).build());
	}

	private static Item item(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		Item item = register(name, factory, properties);
		TAB.add(item);
		return item;
	}

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, VoidGuillotine.id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	private static Block block(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, VoidGuillotine.id(name));
		Block block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(properties.setId(key)));
		item(name, p -> new BlockItem(block, p), new Item.Properties().useBlockDescriptionPrefix());
		return block;
	}

	private static <T extends net.minecraft.world.entity.Entity> EntityType<T> entity(String name, EntityType.Builder<T> builder) {
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, VoidGuillotine.id(name));
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
	}

	private static SoundEvent sound(String name) {
		return Registry.register(BuiltInRegistries.SOUND_EVENT, VoidGuillotine.id(name),
				SoundEvent.createVariableRangeEvent(VoidGuillotine.id(name)));
	}

	private static SimpleParticleType particle(String name) {
		return Registry.register(BuiltInRegistries.PARTICLE_TYPE, VoidGuillotine.id(name), FabricParticleTypes.simple());
	}

	public static void init() {
		// Loading this class performs the registrations above.
	}
}
