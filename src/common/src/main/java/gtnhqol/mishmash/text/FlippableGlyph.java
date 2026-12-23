package gtnhqol.mishmash.text;

/** Added to the game's baked glyph by a mixin. */
public interface FlippableGlyph {

    /** Swaps the top and bottom of the glyph's texture. A second call puts them back. */
    void mishmash$flip();
}
