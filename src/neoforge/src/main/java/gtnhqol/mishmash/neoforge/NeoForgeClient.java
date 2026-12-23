package gtnhqol.mishmash.neoforge;

import com.mojang.blaze3d.platform.InputConstants;
import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.client.Keys;
import gtnhqol.mishmash.client.ConfigScreen;
//#if <=26.3
import gtnhqol.mishmash.f3.F3;
import net.neoforged.fml.ModList;
//#endif
//#if 1.21.1
import gtnhqol.mishmash.f3.legacy.LegacyF3;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.common.NeoForge;
//#endif
import net.minecraft.client.KeyMapping;
//#if >=26.1.2
import net.minecraft.resources.Identifier;
//#endif
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

/** The client half of the NeoForge entry point; {@link NeoForgeEntry} is the other. */
@Mod(value = Mishmash.MODID, dist = Dist.CLIENT)
public final class NeoForgeClient {

    public NeoForgeClient(IEventBus modBus, ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> new ConfigScreen(parent));
        // no default key, as in GT New Horizons
        int unbound = InputConstants.UNKNOWN.getValue();
        //#if <=1.21.1
        String category = Keys.CATEGORY;
        //#else
        KeyMapping.Category category =
                new KeyMapping.Category(Identifier.fromNamespaceAndPath(Mishmash.MODID, "main"));
        //#endif
        //#if <=26.2
        Keys.fastPlace = new KeyMapping(Keys.FAST_PLACE, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYSYM, unbound, category);
        //#else
        Keys.fastPlace = new KeyMapping(Keys.FAST_PLACE, KeyConflictContext.IN_GAME,
                InputConstants.Type.KEYBOARD, unbound, category);
        //#endif

        //#if <=1.21.1
        modBus.addListener((RegisterKeyMappingsEvent e) -> e.register(Keys.fastPlace));
        //#else
        modBus.addListener((RegisterKeyMappingsEvent e) -> {
            e.registerCategory(category);
            e.register(Keys.fastPlace);
        });
        //#endif
        Mishmash.load("pickup into inventory", () -> NeoForgePickup.client(modBus, category));
        Mishmash.load("the use keys", () -> NeoForgeUseKeys.client(modBus, category));
        //#if <=26.3
        Mishmash.load("the F3 panels", () -> F3.init(ModList.get().isLoaded("f3backport")));
        //#endif
        //#if 1.21.1
        Mishmash.load("the F3 entries shown with F3 closed", () -> NeoForge.EVENT_BUS.addListener(
                (RenderGuiEvent.Post e) -> LegacyF3.drawAlwaysOn(e.getGuiGraphics(), 0F)));
        //#endif
    }
}
