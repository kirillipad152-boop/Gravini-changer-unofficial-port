package com.moigferdsrte.n.init;

import com.moigferdsrte.n.N;
import com.moigferdsrte.n.block.GravityCoreBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Function;

import static com.moigferdsrte.n.N.MOD_ID;

public final class ModBlocks {
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final Block GRAVITY_CORE =
            register(ResourceKey.create(Registries.BLOCK, N.id("gravity_core")),
                    GravityCoreBlock::new,
                    BlockBehaviour.Properties.of());


    public static Block register(final ResourceKey<Block> id, final Function<BlockBehaviour.Properties, Block> factory, final BlockBehaviour.Properties properties) {
        Block block = factory.apply(properties.setId(id));
        return Registry.register(BuiltInRegistries.BLOCK, id, block);
    }

    public static void init() {
        LOGGER.info("Registering Blocks for " + MOD_ID);
    }
}
