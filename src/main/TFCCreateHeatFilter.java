package local.tfccreateheatfilter;

import java.util.EnumMap;
import java.util.Map;

import net.dries007.tfc.common.capabilities.heat.Heat;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(TFCCreateHeatFilter.MOD_ID)
public final class TFCCreateHeatFilter {
    public static final String MOD_ID = "tfc_create_heat_filter";

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
    public static final Map<Heat, RegistryObject<Item>> PLACEHOLDERS = new EnumMap<>(Heat.class);

    static {
        for (Heat heat : Heat.values()) {
            String name = "placeholder_" + heat.name().toLowerCase();
            PLACEHOLDERS.put(heat, ITEMS.register(name, () -> new Item(new Item.Properties())));
        }
    }

    public TFCCreateHeatFilter() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modEventBus);

        // NEW: Listen for the creative tab generation event
        modEventBus.addListener(this::addCreative);

        TFCHeatAttributes.register();
    }

    // NEW: Inject our items into the vanilla "Ingredients" tab so JEI indexes them
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            for (RegistryObject<Item> item : PLACEHOLDERS.values()) {
                event.accept(item);
            }
        }
    }
}
