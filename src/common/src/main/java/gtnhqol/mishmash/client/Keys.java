package gtnhqol.mishmash.client;

import net.minecraft.client.KeyMapping;

/** The keys under Controls. The loader module creates and registers them. */
public final class Keys {

    /** The translation key of the fast block placing key, as in Hodgepodge. */
    public static final String FAST_PLACE = "key.fastBlockPlacing.desc";
    //#if <=1.21.1
    /** The section of the controls screen. */
    public static final String CATEGORY = "key.mishmash.category";
    //#endif

    public static KeyMapping fastPlace;

    private Keys() {
    }
}
