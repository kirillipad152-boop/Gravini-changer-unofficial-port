package com.moigferdsrte.n;

import com.moigferdsrte.n.config.NConfigManager;
import com.moigferdsrte.n.command.GravityZoneCommand;
import com.moigferdsrte.n.init.*;
import com.moigferdsrte.n.network.GravityZoneSyncPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;

import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class N implements ModInitializer {
	public static final String MOD_ID = "nr";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		PayloadTypeRegistry.playS2C().register(GravityZoneSyncPayload.TYPE, GravityZoneSyncPayload.STREAM_CODEC);
		NConfigManager.initialize();
		GravityZoneCommand.register();
		ModAttributes.init();
		ModEvents.init();
		ModBlocks.init();
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
