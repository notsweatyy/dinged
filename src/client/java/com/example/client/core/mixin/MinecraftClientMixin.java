package com.example.client.core.mixin;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.server.packs.PackType;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

@Mixin(Minecraft.class)
public class MinecraftClientMixin {
	private static boolean hasPlayedStartupDing = false;

	private static SimpleSoundInstance createDingSound() {
		try {
			Method legacyMethod = SimpleSoundInstance.class.getMethod("forUI", SoundEvent.class, float.class);
			return (SimpleSoundInstance) legacyMethod.invoke(null, SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F);
		} catch (NoSuchMethodException e) {
			try {
				Holder<SoundEvent> sound = Holder.direct(SoundEvents.EXPERIENCE_ORB_PICKUP);
				Method currentMethod = SimpleSoundInstance.class.getMethod("forUI", Holder.class, float.class, float.class);
				return (SimpleSoundInstance) currentMethod.invoke(null, sound, 1.0F, 1.0F);
			} catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException ex) {
				throw new IllegalStateException("Something went wrong while creating the ding sound for this Minecraft version D:", ex);
			}
		} catch (IllegalAccessException | InvocationTargetException e) {
			throw new IllegalStateException("Something went wrong while creating the ding sound for this Minecraft version D:", e);
		}
	}

	@Inject(method = "onGameLoadFinished", at = @At("HEAD"))
	private void onGameLoaded(CallbackInfo ci) {
		// game load
		if (!hasPlayedStartupDing) {
			try {
				Minecraft.getInstance().getSoundManager().play(
						createDingSound()
				);
				hasPlayedStartupDing = true;
				System.out.println("[Ding Mod] Startup Dinged!");
			} catch (Exception e) {
				System.out.println("[Ding Mod] Failed to play startup sound.");
			}
		}

		//world load
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			try {
				client.getSoundManager().play(
						createDingSound()
				);
				System.out.println("[Ding Mod] World Load Dinged!");
			} catch (Exception e) {
				System.out.println("[Ding Mod] Failed to play world load sound.");
			}
		});

		// world save
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			try {
				client.getSoundManager().play(
						createDingSound()
				);
				System.out.println("[Ding Mod] World Saved & Exited Dinged!");
			} catch (Exception e) {
				System.out.println("[Ding Mod] Failed to play world exit sound.");
			}
		});

		//resource reload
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
										createDingSound()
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