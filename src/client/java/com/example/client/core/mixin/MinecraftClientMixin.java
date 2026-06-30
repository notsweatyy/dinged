package com.example.client.core.mixin;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.sounds.SoundEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.server.packs.PackType;

@Mixin(Minecraft.class)
public class MinecraftClientMixin {
	private static boolean hasPlayedStartupDing = false;

	@Inject(method = "onGameLoadFinished", at = @At("HEAD"))
	private void onGameLoaded(CallbackInfo ci) {
		// 1. Play ding when the game finishes booting up
		if (!hasPlayedStartupDing) {
			try {
				Minecraft.getInstance().getSoundManager().play(
						SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F)
				);
				hasPlayedStartupDing = true;
				System.out.println("[Ding Mod] Startup Dinged!");
			} catch (Exception e) {
				System.out.println("[Ding Mod] Failed to play startup sound.");
			}
		}

		// 2. Register the world load listener inside the mixin
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			try {
				client.getSoundManager().play(
						SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F)
				);
				System.out.println("[Ding Mod] World Load Dinged!");
			} catch (Exception e) {
				System.out.println("[Ding Mod] Failed to play world load sound.");
			}
		});

		// 3. Register the world exit/save listener
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			try {
				client.getSoundManager().play(
						SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F)
				);
				System.out.println("[Ding Mod] World Saved & Exited Dinged!");
			} catch (Exception e) {
				System.out.println("[Ding Mod] Failed to play world exit sound.");
			}
		});

		// 4. Register a Resource Reload listener
		ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(
				new SimpleSynchronousResourceReloadListener() {
					@Override
					public net.minecraft.resources.Identifier getFabricId() {
						return net.minecraft.resources.Identifier.fromNamespaceAndPath("dingv2", "resource_reload");
					}

					@Override
					public void onResourceManagerReload(ResourceManager manager) {
						if (hasPlayedStartupDing) {
							try {
								Minecraft.getInstance().getSoundManager().play(
										SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F)
								);
								System.out.println("[Ding Mod] Resource Reload Dinged!");
							} catch (Exception e) {
								System.out.println("[Ding Mod] Failed to play resource reload sound.");
							}
						}
					}
				}
		);
	}
}