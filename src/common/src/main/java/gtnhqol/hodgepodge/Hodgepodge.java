package gtnhqol.hodgepodge;

import com.mojang.logging.LogUtils;
import gtnhqol.hodgepodge.logic.F1Cycle;
import java.nio.file.Path;
import net.minecraft.client.KeyMapping;
import org.slf4j.Logger;

/**
 * State shared by every loader. The loader modules (fabric/, neoforge/, and forge/ for 1.20.1) call {@link #init} and
 * register the key; the tweaks themselves are the mixins.
 */
public final class Hodgepodge {

    public static final String MODID = "hodgepodge";
    public static final Logger LOGGER = LogUtils.getLogger();

    /** The translation key of the fast block placing key, as in Hodgepodge. */
    public static final String KEY_FAST_PLACE = "key.fastBlockPlacing.desc";
    //#if <=1.21.1
    /** The section of the controls screen. */
    public static final String CATEGORY = "key.hodgepodge.category";
    //#endif

    /** Replaced by {@link #init}; the defaults until then. */
    public static volatile Settings settings = new Settings();

    /** Set by the loader module. */
    public static KeyMapping fastPlaceKey;

    public static final F1Cycle F1 = new F1Cycle();

    private Hodgepodge() {
    }

    public static void init(Path configFolder) {
        settings = Settings.load(configFolder.resolve(MODID + ".properties"), LOGGER::warn);
    }
}
