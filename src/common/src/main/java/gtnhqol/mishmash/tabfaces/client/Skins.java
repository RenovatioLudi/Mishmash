package gtnhqol.mishmash.tabfaces.client;

import com.mojang.authlib.GameProfile;
//#if 1.20.1
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
//#elif <=26.2
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.yggdrasil.ProfileResult;
//#else
import com.mojang.authlib.minecraft.SessionService;
import com.mojang.authlib.properties.Property;
import com.mojang.authlib.services.ProfileResult;
//#endif
import gtnhqol.mishmash.Mishmash;
import gtnhqol.mishmash.tabfaces.FaceCache;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
//#if <=1.21.1
import net.minecraft.resources.ResourceLocation;
//#else
import net.minecraft.resources.Identifier;
//#endif

/**
 * Finds a sampled player's skin as the game does: the profile by UUID from the session service, then the texture from
 * the skin manager. Only players with a skin of their own get a face.
 */
public final class Skins {

    //#if <=1.21.1
    private static final FaceCache<UUID, ResourceLocation> CACHE =
    //#else
    private static final FaceCache<UUID, Identifier> CACHE =
    //#endif
            new FaceCache<>(() -> System.nanoTime() / 1_000_000, () -> Mishmash.settings.faceRetrySeconds);

    private static final ExecutorService EXECUTOR = executor();

    private static ExecutorService executor() {
        ThreadPoolExecutor pool = new ThreadPoolExecutor(1, 1, 60, TimeUnit.SECONDS, new LinkedBlockingQueue<>(), r -> {
            Thread t = new Thread(r, "Mishmash server list faces");
            t.setDaemon(true);
            return t;
        });
        pool.allowCoreThreadTimeOut(true);
        return pool;
    }

    private Skins() {
    }

    /** The player's skin texture, or null while there is none. Render thread only. */
    //#if <=1.21.1
    public static ResourceLocation get(UUID id, String name) {
    //#else
    public static Identifier get(UUID id, String name) {
    //#endif
        // Servers that hide who is online send the zero UUID
        if (id == null || (id.getMostSignificantBits() == 0 && id.getLeastSignificantBits() == 0)) return null;
        return CACHE.get(id, (key, found, fetched) -> EXECUTOR.execute(() -> {
            try {
                lookup(key, name, found);
            } catch (RuntimeException e) {
                Mishmash.LOGGER.debug("Failed to get the profile of {}: {}", name, e.toString());
            } finally {
                fetched.run();
            }
        }));
    }

    // Off the render thread: get the player's full profile, and ask for the texture only when it carries a skin.
    //#if 1.20.1
    private static void lookup(UUID id, String name, Consumer<ResourceLocation> found) {
        Minecraft minecraft = Minecraft.getInstance();
        var sessions = minecraft.getMinecraftSessionService();
        GameProfile profile = sessions.fillProfileProperties(new GameProfile(id, name), true);
        if (!sessions.getTextures(profile, true).containsKey(MinecraftProfileTexture.Type.SKIN)) return;
        minecraft.execute(() -> minecraft.getSkinManager().registerSkins(profile, (type, location, texture) -> {
            if (type == MinecraftProfileTexture.Type.SKIN) found.accept(location);
        }, true));
    }
    //#elif 1.21.1
    private static void lookup(UUID id, String name, Consumer<ResourceLocation> found) {
        Minecraft minecraft = Minecraft.getInstance();
        GameProfile profile = withSkin(minecraft.getMinecraftSessionService(), id);
        if (profile == null) return;
        minecraft.execute(() -> minecraft.getSkinManager().getOrLoad(profile)
                .thenAcceptAsync(skin -> found.accept(skin.texture()), minecraft));
    }
    //#else
    private static void lookup(UUID id, String name, Consumer<Identifier> found) {
        Minecraft minecraft = Minecraft.getInstance();
        GameProfile profile = withSkin(minecraft.services().sessionService(), id);
        if (profile == null) return;
        minecraft.execute(() -> minecraft.getSkinManager().get(profile)
                .thenAcceptAsync(skin -> skin.ifPresent(s -> found.accept(s.body().texturePath())), minecraft));
    }
    //#endif

    //#if 1.21.1 26.1.2 26.2
    private static GameProfile withSkin(MinecraftSessionService sessions, UUID id) {
    //#elif >=26.3
    private static GameProfile withSkin(SessionService sessions, UUID id) {
    //#endif
    //#if >=1.21.1
        ProfileResult result = sessions.fetchProfile(id, true);
        if (result == null) return null;
        Property textures = sessions.getPackedTextures(result.profile());
        return textures == null || sessions.unpackTextures(textures).skin() == null ? null : result.profile();
    }
    //#endif
}
