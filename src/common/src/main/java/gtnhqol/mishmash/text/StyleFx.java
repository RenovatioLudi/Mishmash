package gtnhqol.mishmash.text;

import net.minecraft.network.chat.Style;

/** Added to {@code Style} by a mixin. */
public interface StyleFx {

    TextFx mishmash$fx();

    /** A new style like this one with {@code fx}; this one is left as it is. */
    Style mishmash$withFx(TextFx fx);

    /** The effects of {@code style}, or null. */
    static TextFx of(Style style) {
        return (Object) style instanceof StyleFx holder ? holder.mishmash$fx() : null;
    }
}
