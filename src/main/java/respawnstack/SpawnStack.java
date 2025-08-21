package respawnstack;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

import com.mojang.serialization.Codec;

import net.minecraft.datafixer.DataFixTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.PersistentState;
import net.minecraft.world.PersistentStateType;

public class SpawnStack extends PersistentState {
  public static final Codec<SpawnStack> CODEC = Codec.list(ServerPlayerEntity.Respawn.CODEC).xmap(
    list -> new SpawnStack(list),
    SpawnStack::toList
  );

  public static final PersistentStateType<SpawnStack> STATE_TYPE = new PersistentStateType<SpawnStack>(
    RespawnStack.MOD_ID,
    () -> new SpawnStack(),
    CODEC,
    DataFixTypes.PLAYER);

  private final Stack<ServerPlayerEntity.Respawn> inner = new Stack<>();

  public SpawnStack() {}

  private SpawnStack(List<ServerPlayerEntity.Respawn> list) {
    for (ServerPlayerEntity.Respawn respawn: list) {
      this.inner.push(respawn);
    }
  }

  private List<ServerPlayerEntity.Respawn> toList() {
    List<ServerPlayerEntity.Respawn> list = new ArrayList<>();

    for (ServerPlayerEntity.Respawn respawn: this.inner) {
      list.add(respawn);
    }

    return list;
  }

  public ServerPlayerEntity.Respawn push(ServerPlayerEntity.Respawn item) {
    return this.inner.push(item);
  }

  public ServerPlayerEntity.Respawn pop() {
    return this.inner.pop();
  }

  public boolean empty() {
    return this.inner.empty();
  }
}
