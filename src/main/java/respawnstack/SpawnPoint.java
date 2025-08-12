package respawnstack;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SpawnPoint {
  public RegistryKey<World> dimension;
  public BlockPos position;
  public float angle;
  public boolean forced;

  private static NbtCompound posToNbt(BlockPos pos) {
    NbtCompound nbt = new NbtCompound();
    nbt.putInt("x", pos.getX());
    nbt.putInt("y", pos.getY());
    nbt.putInt("z", pos.getZ());
    return nbt;
  }

  private static BlockPos nbtToPos(NbtCompound nbt) {
    return new BlockPos(nbt.getInt("x"), nbt.getInt("y"), nbt.getInt("z"));
  }

  public SpawnPoint(RegistryKey<World> dimension, BlockPos position, float angle, boolean forced) {
    this.dimension = dimension;
    this.position = position;
    this.angle = angle;
    this.forced = forced;
  }

  public SpawnPoint(NbtCompound nbt) {
    Identifier id = Identifier.of(nbt.getString("dimension"));
    this.dimension = RegistryKey.of(RegistryKeys.WORLD, id);
    this.position = nbtToPos(nbt.getCompound("position"));
    this.angle = nbt.getFloat("angle");
    this.forced = nbt.getBoolean("forced");
  }

  public NbtCompound toNbt() {
    NbtCompound nbt = new NbtCompound();
    nbt.putString("dimension", this.dimension.getValue().toString());
    nbt.put("position", posToNbt(this.position));
    nbt.putFloat("angle", this.angle);
    nbt.putBoolean("forced", this.forced);
    return nbt;
  }
}
