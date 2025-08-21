package respawnstack.mixin;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.PersistentStateManager;
import net.minecraft.world.TeleportTarget;
import respawnstack.SpawnStack;

import java.util.Optional;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

@Mixin(ServerPlayerEntity.class)
public class ServerPlayerEntityMixin {
	@Unique
	private static final Logger LOGGER = LoggerFactory.getLogger(ServerPlayerEntityMixin.class);

	@Shadow
	@Nullable
	private ServerPlayerEntity.Respawn respawn;

	private SpawnStack spawnStack;

	@Inject(method = "<init>", at = @At("RETURN"))
	private void initSpawnStack(CallbackInfo ci) {
		ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;

		PersistentStateManager stateManage = player.getServerWorld().getPersistentStateManager();
		this.spawnStack = stateManage.getOrCreate(SpawnStack.STATE_TYPE);
	}

	@Inject(method = "getRespawnTarget", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/server/network/ServerPlayerEntity;findRespawnPosition(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/server/network/ServerPlayerEntity$Respawn;Z)Ljava/util/Optional;", shift = At.Shift.AFTER), cancellable = true)
	private void popRespawnStack(boolean alive, TeleportTarget.PostDimensionTransition postDimensionTransition, CallbackInfoReturnable<TeleportTarget> ci, @Local LocalRef<Optional<?>> optional) {
		if (optional.get().isEmpty() && !this.spawnStack.empty()) {
			ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;

			this.respawn = this.spawnStack.pop();
			LOGGER.info("Restore spawn point {}", this.respawn);

			// Recursively try previous respawn points
			ci.setReturnValue(player.getRespawnTarget(alive, postDimensionTransition));
		}
	}

	@Inject(method = "setSpawnPoint", at = @At("HEAD"))
	private void pushRespawnStack(CallbackInfo ci) {
		if (this.respawn != null) {
			LOGGER.info("Save spawn point {}", this.respawn);

			// We add the PREVIOUS respawn point
			this.spawnStack.push(this.respawn);
		}
	}
}
