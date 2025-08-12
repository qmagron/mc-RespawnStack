package respawnstack;

import java.util.Stack;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

public class SpawnStack extends Stack<SpawnPoint> {
  public SpawnStack() {
    super();
  }

  public SpawnStack(NbtList nbtList) {
    nbtList.forEach(nbt -> {
      this.push(new SpawnPoint((NbtCompound) nbt));
    });
  }

  public NbtList toNbt() {
    NbtList nbtList = new NbtList();

    while (!this.empty()) {
      nbtList.add(this.pop().toNbt());
    }

    return nbtList;
  }
}
