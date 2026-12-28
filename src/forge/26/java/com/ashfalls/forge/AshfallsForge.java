package com.ashfalls.forge;

import com.ashfalls.Ashfalls;
import com.ashfalls.command.AshfallCommand;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.RegisterEvent;

@Mod(Ashfalls.ID)
public final class AshfallsForge {
    public AshfallsForge(FMLJavaModLoadingContext context) {
        Ashfalls.init(new ForgePlatform());
        RegisterEvent.getBus(context.getModBusGroup()).addListener(ForgeContent::register);
        RegisterCommandsEvent.BUS.addListener(event -> AshfallCommand.register(event.getDispatcher()));
    }
}
