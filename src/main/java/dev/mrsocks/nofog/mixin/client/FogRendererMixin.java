package dev.mrsocks.nofog.mixin.client;

import java.util.List;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.mrsocks.nofog.FogKind;
import dev.mrsocks.nofog.NoFogByMrSocksClient;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.fog.environment.AtmosphericFogEnvironment;
import net.minecraft.client.renderer.fog.environment.BlindnessFogEnvironment;
import net.minecraft.client.renderer.fog.environment.DarknessFogEnvironment;
import net.minecraft.client.renderer.fog.environment.FogEnvironment;
import net.minecraft.client.renderer.fog.environment.LavaFogEnvironment;
import net.minecraft.client.renderer.fog.environment.MobEffectFogEnvironment;
import net.minecraft.client.renderer.fog.environment.PowderedSnowFogEnvironment;
import net.minecraft.client.renderer.fog.environment.WaterFogEnvironment;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.material.FogType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public class FogRendererMixin {
	@Shadow
	@Final
	private static List<FogEnvironment> FOG_ENVIRONMENTS;

	// Start from "no fog". Whichever environment Minecraft applies overwrites all four distances; if every
	// applicable one is toggled off, these stay. Left alone they would be 0, which is solid fog.
	@Inject(method = "setupFog", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/fog/FogRenderer;computeFogColor(Lnet/minecraft/client/Camera;FLnet/minecraft/client/multiplayer/ClientLevel;IFLorg/joml/Vector4f;)V"))
	private void nofogbymrsocks$startWithoutFog(CallbackInfoReturnable<FogData> cir, @Local FogData fog) {
		fog.environmentalStart = Float.MAX_VALUE;
		fog.environmentalEnd = Float.MAX_VALUE;
		fog.skyEnd = Float.MAX_VALUE;
		fog.cloudEnd = Float.MAX_VALUE;
	}

	// Minecraft applies the first applicable environment, so calling a toggled-off one "not applicable" lets the
	// next one through.
	@WrapOperation(method = "setupFog", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/fog/environment/FogEnvironment;isApplicable(Lnet/minecraft/world/level/material/FogType;Lnet/minecraft/world/entity/Entity;)Z"))
	private boolean nofogbymrsocks$skipHiddenFog(FogEnvironment environment, FogType type, Entity entity,
			Operation<Boolean> original) {
		return original.call(environment, type, entity) && nofogbymrsocks$isVisible(environment);
	}

	// Blindness and Darkness also darken the fog colour, which every shown fog shares. When some fog is shown, a
	// toggled-off effect must not darken it. With no fog shown the colour only tints the sky, so leave it alone.
	@WrapOperation(method = "computeFogColor", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/fog/environment/FogEnvironment;modifiesDarkness()Z"))
	private boolean nofogbymrsocks$skipHiddenDarkening(FogEnvironment environment, Operation<Boolean> original,
			@Local FogType type, @Local Entity entity) {
		boolean hiddenEffect = environment instanceof MobEffectFogEnvironment && !nofogbymrsocks$isVisible(environment);
		return original.call(environment) && !(hiddenEffect && nofogbymrsocks$isAnyFogShown(type, entity));
	}

	// Render distance fog is not an environment: setupFog adds it afterwards, so remove it on the way out.
	@Inject(method = "setupFog", at = @At("RETURN"))
	private void nofogbymrsocks$removeRenderDistanceFog(CallbackInfoReturnable<FogData> cir) {
		if (!NoFogByMrSocksClient.settings().isVisible(FogKind.RENDER_DISTANCE)) {
			FogData fog = cir.getReturnValue();
			fog.renderDistanceStart = Float.MAX_VALUE;
			fog.renderDistanceEnd = Float.MAX_VALUE;
		}
	}

	@Unique
	private static boolean nofogbymrsocks$isAnyFogShown(FogType type, Entity entity) {
		return NoFogByMrSocksClient.settings().isVisible(FogKind.RENDER_DISTANCE)
				|| FOG_ENVIRONMENTS.stream().anyMatch(environment ->
						environment.isApplicable(type, entity) && nofogbymrsocks$isVisible(environment));
	}

	@Unique
	private static boolean nofogbymrsocks$isVisible(FogEnvironment environment) {
		FogKind kind = switch (environment) {
			case AtmosphericFogEnvironment _ -> FogKind.ATMOSPHERE;
			case WaterFogEnvironment _ -> FogKind.WATER;
			case LavaFogEnvironment _ -> FogKind.LAVA;
			case PowderedSnowFogEnvironment _ -> FogKind.POWDER_SNOW;
			case BlindnessFogEnvironment _ -> FogKind.BLINDNESS;
			case DarknessFogEnvironment _ -> FogKind.DARKNESS;
			// A fog added by another mod: not ours to hide.
			default -> null;
		};
		return kind == null || NoFogByMrSocksClient.settings().isVisible(kind);
	}
}
