package gtnhqol.mishmash;

import com.mojang.logging.LogUtils;
import gtnhqol.mishmash.logic.F1Cycle;
import java.nio.file.Path;
import org.slf4j.Logger;

/**
 * State shared by every loader, on both sides. The loader modules (fabric/, neoforge/, and forge/ for 1.20.1) call
 * {@link #init} and register the keys; the features themselves are mostly mixins. No client classes here: a dedicated
 * server loads this.
 */
public final class Mishmash {

    public static final String MODID = "mishmash";
    public static final Logger LOGGER = LogUtils.getLogger();

    /** Replaced by {@link #init}; the defaults until then. */
    public static volatile Settings settings = new Settings();

    public static final F1Cycle F1 = new F1Cycle();

    private Mishmash() {
    }

    public static void init(Path configFolder) {
        settings = Settings.load(configFolder.resolve(MODID + ".properties"), LOGGER::warn);
    }

    /** Sets one feature up. One that fails, say on a game update, is logged and the rest still load. */
    public static void load(String feature, Runnable setUp) {
        try {
            setUp.run();
        } catch (Exception | LinkageError e) {
            LOGGER.error("Could not load {}; the rest of Mishmash still works", feature, e);
        }
    }
}
