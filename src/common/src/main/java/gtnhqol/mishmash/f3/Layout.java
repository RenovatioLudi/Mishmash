package gtnhqol.mishmash.f3;

/**
 * Which column each panel goes in, as Angelica decides it: the untitled lines first, then every panel in its own column
 * if it fits, else in the other one, else squeezed in while a column is not full.
 */
public final class Layout {

    public static final int MARGIN_TOP = 2;
    public static final int SPACING = 9;

    private final int[] column = new int[2];
    private final int[] maximum = new int[2];

    /**
     * Places panels given in their sort order. {@code heights}, {@code homes} and {@code priority} describe them;
     * {@code sides} receives each one's column (-1 for one that does not fit) and {@code tops} its top edge.
     */
    public void assign(int[] heights, int[] homes, int priority, int leftHeight, int rightHeight, boolean oneColumn,
            int[] sides, int[] tops) {
        column[0] = column[1] = MARGIN_TOP;
        maximum[0] = leftHeight;
        maximum[1] = rightHeight;
        for (int i = 0; i < heights.length; i++) sides[i] = -1;
        if (priority >= 0) place(priority, oneColumn ? Panel.LEFT : homes[priority], heights, sides, tops);
        if (oneColumn) {
            for (int i = 0; i < heights.length; i++) {
                if (sides[i] < 0 && column[0] < maximum[0]) place(i, Panel.LEFT, heights, sides, tops);
            }
            return;
        }
        for (int pass = 0; pass < 2; pass++) {
            for (int i = 0; i < heights.length; i++) {
                int side = pass == 0 ? homes[i] : 1 - homes[i];
                if (sides[i] < 0 && column[side] + heights[i] <= maximum[side]) place(i, side, heights, sides, tops);
            }
        }
        for (int i = 0; i < heights.length; i++) {
            if (sides[i] >= 0) continue;
            int side = column[homes[i]] < maximum[homes[i]] ? homes[i] : 1 - homes[i];
            if (column[side] < maximum[side]) place(i, side, heights, sides, tops);
        }
    }

    private void place(int panel, int side, int[] heights, int[] sides, int[] tops) {
        sides[panel] = side;
        tops[panel] = column[side];
        column[side] += heights[panel] + SPACING;
    }
}
