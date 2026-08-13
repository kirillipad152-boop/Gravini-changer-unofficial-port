package com.moigferdsrte.n.client;

import net.minecraft.SharedConstants;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.pack.PackFormat;
import net.minecraft.world.level.storage.DataVersion;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CapeAnimationUtilTest {
    private static final float DELTA = 1.0E-5F;

    @BeforeAll
    static void bootstrap() {
        SharedConstants.setVersion(new net.minecraft.WorldVersion() {
            @Override
            public DataVersion dataVersion() {
                return new DataVersion(SharedConstants.WORLD_VERSION, DataVersion.MAIN_SERIES);
            }

            @Override
            public String id() {
                return "1.21.11";
            }

            @Override
            public String name() {
                return "1.21.11";
            }

            @Override
            public int protocolVersion() {
                return SharedConstants.RELEASE_NETWORK_PROTOCOL_VERSION;
            }

            @Override
            public PackFormat packVersion(PackType packType) {
                return PackFormat.of(SharedConstants.WORLD_VERSION);
            }

            @Override
            public java.util.Date buildTime() {
                return new java.util.Date(0L);
            }

            @Override
            public boolean stable() {
                return true;
            }
        });
        Bootstrap.bootStrap();
    }

    @Test
    void localVerticalLagOnlyChangesCapeFlap() {
        AvatarRenderState state = new AvatarRenderState();

        CapeAnimationUtil.applyLocalMovement(state, new Vec3(0.0, 1.0, 0.0), 0.0F, 0.0F, 0.0F);

        assertEquals(10.0F, state.capeFlap, DELTA);
        assertEquals(0.0F, state.capeLean, DELTA);
        assertEquals(0.0F, state.capeLean2, DELTA);
    }

    @Test
    void localSideLagOnlyChangesSideLean() {
        AvatarRenderState state = new AvatarRenderState();

        CapeAnimationUtil.applyLocalMovement(state, new Vec3(1.0, 0.0, 0.0), 0.0F, 0.0F, 0.0F);

        assertEquals(0.0F, state.capeFlap, DELTA);
        assertEquals(0.0F, state.capeLean, DELTA);
        assertEquals(-20.0F, state.capeLean2, DELTA);
    }
}
