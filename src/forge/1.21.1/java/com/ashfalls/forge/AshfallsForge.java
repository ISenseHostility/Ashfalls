package com.ashfalls.forge;

import com.ashfalls.Ashfalls;
import com.ashfalls.command.AshfallCommand;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Ashfalls.ID)
public final class AshfallsForge {
    public AshfallsForge(FMLJavaModLoadingContext context) {
        Ashfalls.init(new ForgePlatform());
        context.getModEventBus().addListener(ForgeContent::register);
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent event) -> AshfallCommand.register(event.getDispatcher()));
    }
}
