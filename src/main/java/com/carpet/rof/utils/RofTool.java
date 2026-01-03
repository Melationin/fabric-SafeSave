package com.carpet.rof.utils;
import net.minecraft.server.world.ServerWorld;
import java.nio.file.Path;
public class RofTool {
    public static Path getSavePath(ServerWorld world) {
        return world.getServer().session.getWorldDirectory(world.getRegistryKey());
    }
}

