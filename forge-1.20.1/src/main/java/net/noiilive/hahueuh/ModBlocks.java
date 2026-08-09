package net.noiilive.hahueuh;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, HahUeuh.MODID);

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, HahUeuh.MODID);

    // Emerald ore in every respect but the biome restriction: same strength, same tool tier, same
    // vein size and height band, so it reads as a familiar find rather than a new rule to learn.
    public static final RegistryObject<net.minecraft.world.level.block.Block> GLINTSTONE_ORE =
            BLOCKS.register("glintstone_ore",
                    () -> new net.minecraft.world.level.block.DropExperienceBlock(
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.STONE)
                                    .requiresCorrectToolForDrops()
                                    .strength(3.0f, 3.0f),
                            net.minecraft.util.valueproviders.UniformInt.of(3, 7)));

    public static final RegistryObject<net.minecraft.world.level.block.Block> DEEPSLATE_GLINTSTONE_ORE =
            BLOCKS.register("deepslate_glintstone_ore",
                    () -> new net.minecraft.world.level.block.DropExperienceBlock(
                            BlockBehaviour.Properties.of()
                                    .mapColor(MapColor.DEEPSLATE)
                                    .requiresCorrectToolForDrops()
                                    .strength(4.5f, 3.0f)
                                    .sound(net.minecraft.world.level.block.SoundType.DEEPSLATE),
                            net.minecraft.util.valueproviders.UniformInt.of(3, 7)));

    public static final RegistryObject<PocketVoidBlock> POCKET_VOID = BLOCKS.register("pocket_void",
            () -> new PocketVoidBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(-1.0f, 3_600_000.0f)
                    .noLootTable()
                    .isValidSpawn((s, l, p, e) -> false)
                    .pushReaction(PushReaction.BLOCK)
                    .lightLevel(s -> 0)));

    public static final RegistryObject<BlockEntityType<PocketVoidBlockEntity>> POCKET_VOID_BE =
            BLOCK_ENTITIES.register("pocket_void",
                    () -> BlockEntityType.Builder.of(PocketVoidBlockEntity::new, POCKET_VOID.get()).build(null));

    private ModBlocks() {}
}
