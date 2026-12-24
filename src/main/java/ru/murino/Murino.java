package ru.murino;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class Murino implements ModInitializer {
    @Override
    public void onInitialize() {
        Registry.register(Registries.CHUNK_GENERATOR, Identifier.of("murino", "murino"), MurinoGenerator.CODEC);
        Item mortgage = Registry.register(Registries.ITEM, Identifier.of("murino", "mortgage"),
            new Item(new Item.Settings().maxCount(1)) {
                @Override
                public ActionResult useOnBlock(ItemUsageContext ctx) {
                    World world = ctx.getWorld();
                    if (!world.isClient) {
                        build(world, ctx.getBlockPos().up());
                        if (ctx.getPlayer() != null)
                            ctx.getPlayer().sendMessage(Text.translatable("murino.done"), false);
                    }
                    return ActionResult.success(world.isClient);
                }
            });
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(g -> g.add(mortgage));
    }

    // 25 этажей, 15x11, строится к востоку и югу от точки клика
    private static void build(World world, BlockPos start) {
        int height = 100;
        for (int y = 0; y <= height; y++)
            for (int x = 0; x < 15; x++)
                for (int z = 0; z < 11; z++) {
                    boolean side = x == 0 || x == 14;
                    boolean front = z == 0 || z == 10;
                    BlockState s = Blocks.AIR.getDefaultState();
                    if (y == height) s = Blocks.GRAY_CONCRETE.getDefaultState();
                    else if (y % 4 == 0) s = Blocks.SMOOTH_STONE.getDefaultState();
                    else if (front && y % 4 >= 2 && x % 3 != 1 && !side) s = Blocks.GLASS.getDefaultState();
                    else if (side && z >= 4 && z <= 6) s = Blocks.ORANGE_CONCRETE.getDefaultState();
                    else if (side || front) s = Blocks.WHITE_CONCRETE.getDefaultState();
                    else if (x == 7 && z == 5 && y % 4 == 3) s = Blocks.SEA_LANTERN.getDefaultState();
                    if (x == 7 && z == 0 && (y == 1 || y == 2)) s = Blocks.AIR.getDefaultState();
                    world.setBlockState(start.add(x, y, z), s);
                }
    }
}
