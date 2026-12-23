package gtnhqol.hodgepodge.logic;

import java.io.IOException;
import java.net.ServerSocket;

public final class LanPort {

    private LanPort() {
    }

    /** Whether a server could listen on {@code port} right now. */
    public static boolean isFree(int port) {
        try (ServerSocket socket = new ServerSocket(port)) {
            return true;
        } catch (IOException | IllegalArgumentException | SecurityException e) {
            return false;
        }
    }
}
