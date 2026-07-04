package local.tfccreateheatfilter;

import net.minecraftforge.fml.common.Mod;

@Mod(TFCCreateHeatFilter.MOD_ID)
public final class TFCCreateHeatFilter {
    public static final String MOD_ID = "tfc_create_heat_filter";

    public TFCCreateHeatFilter() {
        TFCHeatAttributes.register();
    }
}
