package local.tfccreateheatfilter;

import java.util.List;
import java.util.Map;

import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttributeType;

import net.dries007.tfc.common.capabilities.heat.Heat;
import net.dries007.tfc.common.capabilities.heat.HeatCapability;
import net.dries007.tfc.common.capabilities.heat.IHeat;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.RegistryObject;

public final class TFCHeatAttributes {
    private static final String BAND_KEY = "HeatBand";

    public static final ItemAttributeType EXACT_BAND = new HeatBandAttributeType(Mode.EXACT);
    public static final ItemAttributeType AT_LEAST_BAND = new HeatBandAttributeType(Mode.AT_LEAST);

    private TFCHeatAttributes() {
    }

    public static void register() {
        Registry<ItemAttributeType> registry = CreateBuiltInRegistries.ITEM_ATTRIBUTE_TYPE;
        ResourceLocation exactId = id("heat_band");
        ResourceLocation atLeastId = id("heat_at_least");

        if (registry.containsKey(exactId) && registry.containsKey(atLeastId)) {
            return;
        }

        if (registry instanceof MappedRegistry<ItemAttributeType> mappedRegistry) {
            mappedRegistry.unfreeze();
            registerMissing(registry, exactId, EXACT_BAND);
            registerMissing(registry, atLeastId, AT_LEAST_BAND);
            mappedRegistry.freeze();
            return;
        }

        registerMissing(registry, exactId, EXACT_BAND);
        registerMissing(registry, atLeastId, AT_LEAST_BAND);
    }

    private static void registerMissing(Registry<ItemAttributeType> registry, ResourceLocation id, ItemAttributeType type) {
        if (!registry.containsKey(id)) {
            Registry.register(registry, id, type);
        }
    }

    private static ResourceLocation id(String path) {
        return new ResourceLocation(TFCCreateHeatFilter.MOD_ID, path);
    }

    // Retains our previous fix for the level check
    private static Heat currentBand(ItemStack stack, Level level) {
        if (level == null) {
            return null;
        }
        IHeat heat = HeatCapability.get(stack);
        return heat == null ? null : Heat.getHeat(heat.getTemperature());
    }

    private enum Mode {
        EXACT("heat_band"),
        AT_LEAST("heat_at_least");

        private final String translationKey;

        Mode(String translationKey) {
            this.translationKey = translationKey;
        }

        private boolean matches(Heat current, Heat required) {
            return switch (this) {
                case EXACT -> current == required;
                case AT_LEAST -> current.ordinal() >= required.ordinal();
            };
        }
    }

    private static final class HeatBandAttributeType implements ItemAttributeType {
        private final Mode mode;

        private HeatBandAttributeType(Mode mode) {
            this.mode = mode;
        }

        @Override
        public ItemAttribute createAttribute() {
            return new HeatBandAttribute(this, mode);
        }

        @Override
        public List<ItemAttribute> getAllAttributes(ItemStack stack, Level level) {
            Item item = stack.getItem();

            // NEW: Check if the item in the filter menu is one of our placeholders
            for (Map.Entry<Heat, RegistryObject<Item>> entry : TFCCreateHeatFilter.PLACEHOLDERS.entrySet()) {
                if (item == entry.getValue().get()) {
                    // Bypass the TFC capability check and directly return this heat band
                    return List.of(new HeatBandAttribute(this, mode, entry.getKey()));
                }
            }

            // Normal behavior for real TFC items
            Heat band = currentBand(stack, level);
            return band == null ? List.of() : List.of(new HeatBandAttribute(this, mode, band));
        }
    }

    private static final class HeatBandAttribute implements ItemAttribute {
        private final ItemAttributeType type;
        private final Mode mode;
        private Heat band = Heat.WARMING;

        private HeatBandAttribute(ItemAttributeType type, Mode mode) {
            this.type = type;
            this.mode = mode;
        }

        private HeatBandAttribute(ItemAttributeType type, Mode mode, Heat band) {
            this(type, mode);
            this.band = band;
        }

        @Override
        public boolean appliesTo(ItemStack stack, Level level) {
            Heat current = currentBand(stack, level);
            return current != null && mode.matches(current, band);
        }

        @Override
        public ItemAttributeType getType() {
            return type;
        }

        @Override
        public void save(CompoundTag tag) {
            tag.putString(BAND_KEY, band.name());
        }

        @Override
        public void load(CompoundTag tag) {
            if (!tag.contains(BAND_KEY)) {
                return;
            }

            try {
                band = Heat.valueOf(tag.getString(BAND_KEY));
            } catch (IllegalArgumentException ignored) {
                band = Heat.WARMING;
            }
        }

        @Override
        public MutableComponent format(boolean inverted) {
            String key = "tfc_create_heat_filter.item_attributes." + mode.translationKey + (inverted ? ".inverted" : "");
            return Component.translatable(key, band.getDisplayName());
        }

        @Override
        public String getTranslationKey() {
            return mode.translationKey;
        }
    }
}
