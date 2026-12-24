package ru.murino;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ChunkRegion;
import net.minecraft.world.HeightLimitView;
import net.minecraft.world.Heightmap;
import net.minecraft.world.StructureWorldAccess;
import net.minecraft.world.biome.source.BiomeAccess;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.StructureAccessor;
import net.minecraft.world.gen.chunk.Blender;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.VerticalBlockSample;
import net.minecraft.world.gen.noise.NoiseConfig;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public class MurinoGenerator extends ChunkGenerator {
    public static final MapCodec<MurinoGenerator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
        BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource)
    ).apply(i, MurinoGenerator::new));

    public MurinoGenerator(BiomeSource source) { super(source); }

    // один блок мира: земля на y=0, дома 14x10 на сетке 24x20
    private static BlockState at(int wx, int y, int wz) {
        if (y == -64) return Blocks.BEDROCK.getDefaultState();
        if (y < 0) return Blocks.STONE.getDefaultState();
        int x = Math.floorMod(wx, 24), z = Math.floorMod(wz, 20);
        int bx = Math.floorDiv(wx, 24), bz = Math.floorDiv(wz, 20);
        boolean house = x < 14 && z < 10;
        if (y == 0) return (house ? Blocks.SMOOTH_STONE : Blocks.GRAY_CONCRETE).getDefaultState();
        if (!house) {
            // припаркованные машины
            if (y == 1 && z >= 12 && z <= 13 && x % 5 < 3)
                return (Math.floorMod(wx / 5 + bz, 2) == 0 ? Blocks.RED_CONCRETE : Blocks.BLUE_CONCRETE).getDefaultState();
            return Blocks.AIR.getDefaultState();
        }
        int top = (17 + Math.floorMod(bx * 7 + bz * 13, 9)) * 4;
        if (y > top) return Blocks.AIR.getDefaultState();
        if (y == top) return Blocks.GRAY_CONCRETE.getDefaultState();
        if (y % 4 == 0) return Blocks.SMOOTH_STONE.getDefaultState();
        boolean side = x == 0 || x == 13, front = z == 0 || z == 9;
        if (front && (x == 6 || x == 7) && y < 3) return Blocks.AIR.getDefaultState();
        if (front && !side && x % 3 != 0 && y % 4 >= 2) return Blocks.GLASS.getDefaultState();
        if (side && z >= 3 && z <= 6)
            return (Math.floorMod(bx + bz, 2) == 0 ? Blocks.ORANGE_CONCRETE : Blocks.YELLOW_CONCRETE).getDefaultState();
        if (side || front) return Blocks.WHITE_CONCRETE.getDefaultState();
        if (x == 7 && z == 5 && y % 4 == 3) return Blocks.SEA_LANTERN.getDefaultState();
        return Blocks.AIR.getDefaultState();
    }

    @Override
    public CompletableFuture<Chunk> populateNoise(Blender b, NoiseConfig n, StructureAccessor s, Chunk chunk) {
        BlockPos.Mutable p = new BlockPos.Mutable();
        for (int x = 0; x < 16; x++)
            for (int z = 0; z < 16; z++)
                for (int y = -64; y <= 100; y++) {
                    int wx = chunk.getPos().getStartX() + x, wz = chunk.getPos().getStartZ() + z;
                    BlockState state = at(wx, y, wz);
                    if (!state.isAir()) chunk.setBlockState(p.set(wx, y, wz), state, false);
                }
        return CompletableFuture.completedFuture(chunk);
    }

    @Override protected MapCodec<? extends ChunkGenerator> getCodec() { return CODEC; }
    @Override public void carve(ChunkRegion r, long seed, NoiseConfig n, BiomeAccess b, StructureAccessor s, Chunk c, GenerationStep.Carver step) {}
    @Override public void buildSurface(ChunkRegion r, StructureAccessor s, NoiseConfig n, Chunk c) {}
    @Override public void generateFeatures(StructureWorldAccess w, Chunk c, StructureAccessor s) {}
    @Override public void populateEntities(ChunkRegion r) {}
    @Override public int getWorldHeight() { return 384; }
    @Override public int getSeaLevel() { return -63; }
    @Override public int getMinimumY() { return -64; }
    @Override public int getHeight(int x, int z, Heightmap.Type t, HeightLimitView w, NoiseConfig n) {
        for (int y = 100; y > -64; y--) if (!at(x, y, z).isAir()) return y + 1;
        return -63;
    }
    @Override public VerticalBlockSample getColumnSample(int x, int z, HeightLimitView w, NoiseConfig n) {
        BlockState[] col = new BlockState[165];
        for (int i = 0; i < col.length; i++) col[i] = at(x, i - 64, z);
        return new VerticalBlockSample(-64, col);
    }
    @Override public void getDebugHudText(List<String> t, NoiseConfig n, BlockPos pos) {}
}
