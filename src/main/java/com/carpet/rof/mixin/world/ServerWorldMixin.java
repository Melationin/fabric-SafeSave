package com.carpet.rof.mixin.world;

import com.carpet.rof.utils.BlockEventPreQueue;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import net.minecraft.block.Block;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.BlockEvent;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.MutableWorldProperties;
import net.minecraft.world.World;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.tick.TickManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@SuppressWarnings("ConstantValue")
@Mixin(ServerWorld.class)
public abstract class ServerWorldMixin extends World  {


    private BlockEventPreQueue blockEventPreQueue;


    //? >=1.21.4 {
    protected ServerWorldMixin(MutableWorldProperties properties, RegistryKey<World> registryRef, DynamicRegistryManager registryManager, RegistryEntry<DimensionType> dimensionEntry, boolean isClient, boolean debugWorld, long seed, int maxChainedNeighborUpdates) {
        super(properties, registryRef, registryManager, dimensionEntry, isClient, debugWorld, seed, maxChainedNeighborUpdates);
    }
    //?} else {
    /*protected ServerWorldMixin(MutableWorldProperties properties, RegistryKey<World> registryRef, DynamicRegistryManager registryManager, RegistryEntry<DimensionType> dimensionEntry, Supplier<Profiler> profiler, boolean isClient, boolean debugWorld, long biomeAccess, int maxChainedNeighborUpdates) {
        super(properties, registryRef, registryManager, dimensionEntry, profiler, isClient, debugWorld, biomeAccess, maxChainedNeighborUpdates);
    }

    *///?}


    @Shadow public abstract TickManager getTickManager();

    @Shadow @Final public ObjectLinkedOpenHashSet<BlockEvent> syncedBlockEventQueue;

    @Shadow public abstract void addSyncedBlockEvent(BlockPos pos, Block block, int type, int data);




    @Inject(method = "save",at = @At(value = "HEAD"))
    void saveWorld(CallbackInfo ci){

        blockEventPreQueue.loadFromBEqueue((ServerWorld)(Object)this);
        blockEventPreQueue.Save((ServerWorld)(Object)this);
    }

    @Inject(method = "<init>",at = @At(value = "RETURN"))
    void loadWorld(CallbackInfo ci){
       blockEventPreQueue = new BlockEventPreQueue();
        blockEventPreQueue.load((ServerWorld)(Object)this);
    }

    @Inject(method = "processSyncedBlockEvents",at = @At(value = "HEAD"))
    void processSyncedBlockEvents(CallbackInfo ci){
        var queue = blockEventPreQueue.getPreBlockEventQueue();
        System.out.println("Processing Synced BlockEvents: queue size: " + queue.size());
        if(!queue.isEmpty()){
            for (var blockEvent : queue) {
                if(this.isChunkLoaded(blockEvent.x>>4,blockEvent.z>>4)){
                    BlockEvent blockEvent1 = new BlockEvent(
                            new BlockPos(blockEvent.x,blockEvent.y,blockEvent.z),
                            this.getBlockState(new BlockPos(blockEvent.x,blockEvent.y,blockEvent.z)).getBlock(),
                            blockEvent.type,
                            blockEvent.data);
                    System.out.println("addPreBlockEvent:");
                    System.out.println("\t Pos:"+blockEvent1.pos().toString() +" block:"+ blockEvent1.block().toString() +" type:"+blockEvent.type+" data:"+blockEvent.data);

                    this.syncedBlockEventQueue.add(
                            blockEvent1
                    );
                }
            }

            queue.clear();
        }
    }



    @Inject(method = "addSyncedBlockEvent",at = @At(value = "HEAD"))
    void addSyncedBlockEvent(BlockPos pos, Block block, int type, int data, CallbackInfo ci) {
        System.out.println("addSyncedBlockEvent:");
        System.out.println("\t Pos:"+pos.toString() +" block:"+ block.toString() +" type:"+type +" data:"+data);
    }

}

