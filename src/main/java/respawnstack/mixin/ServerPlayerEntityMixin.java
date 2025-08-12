package respawnstack.mixin;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.TeleportTarget;
import net.minecraft.world.World;
import respawnstack.RespawnStack;
import respawnstack.SpawnPoint;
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

	@Shadow private RegistryKey<World> spawnPointDimension;
	@Nullable
	@Shadow private BlockPos spawnPointPosition;
	@Shadow private boolean spawnForced;
	@Shadow private float spawnAngle;

	private SpawnStack spawnStack = new SpawnStack();

	@Inject(method = "getRespawnTarget", at = @At(value = "INVOKE_ASSIGN", target = "Lnet/minecraft/server/network/ServerPlayerEntity;findRespawnPosition(Lnet/minecraft/server/world/ServerWorld;Lnet/minecraft/util/math/BlockPos;FZZ)Ljava/util/Optional;", shift = At.Shift.AFTER), cancellable = true)
	private void popRespawnStack(boolean alive, TeleportTarget.PostDimensionTransition postDimensionTransition, CallbackInfoReturnable<TeleportTarget> ci, @Local LocalRef<Optional<?>> optional) {
		if (optional.get().isEmpty() && !spawnStack.empty()) {
			ServerPlayerEntity player = (ServerPlayerEntity) (Object) this;

			SpawnPoint spawn = spawnStack.pop();
			this.spawnPointDimension = spawn.dimension;
			this.spawnPointPosition = spawn.position;
			this.spawnAngle = spawn.angle;
			this.spawnForced = spawn.forced;
			LOGGER.info("Restore spawn point {} ({})", this.spawnPointPosition, this.spawnPointDimension.getValue());

			// Recursively try previous respawn points
			ci.setReturnValue(player.getRespawnTarget(alive, postDimensionTransition));
		}
	}

	@Inject(method = "setSpawnPoint", at = @At("HEAD"))
	private void pushRespawnStack(CallbackInfo ci) {
		if (this.spawnPointPosition != null) {
			LOGGER.info("Save spawn point {} ({})", this.spawnPointPosition, this.spawnPointDimension.getValue());

			// We add the PREVIOUS respawn point
			spawnStack.push(new SpawnPoint(
				this.spawnPointDimension,
				this.spawnPointPosition,
				this.spawnAngle,
				this.spawnForced
			));
		}
	}

	@Inject(method = "readCustomDataFromNbt", at = @At("HEAD"))
	private void readSpawnStack(NbtCompound nbt, CallbackInfo ci) {
		this.spawnStack = new SpawnStack(nbt.getList(RespawnStack.MOD_ID, NbtCompound.COMPOUND_TYPE));
	}

	@Inject(method = "writeCustomDataToNbt", at = @At("HEAD"))
	private void writeSpawnStack(NbtCompound nbt, CallbackInfo ci) {
		nbt.put(RespawnStack.MOD_ID, this.spawnStack.toNbt());
	}

	@Inject(method = "copyFrom", at = @At("HEAD"))
	private void copySpawnStack(ServerPlayerEntity oldPlayer, boolean alive, CallbackInfo ci) {
		ServerPlayerEntityMixin oldMixin = (ServerPlayerEntityMixin) (Object) oldPlayer;
		this.spawnStack.clear();
		this.spawnStack.addAll(oldMixin.spawnStack);
	}
}
