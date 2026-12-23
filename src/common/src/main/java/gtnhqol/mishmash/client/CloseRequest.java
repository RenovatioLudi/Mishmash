package gtnhqol.mishmash.client;

/** Added to the window on 26.x: forgets that the player asked to close it. */
public interface CloseRequest {

    void mishmash$clearCloseRequest();
}
