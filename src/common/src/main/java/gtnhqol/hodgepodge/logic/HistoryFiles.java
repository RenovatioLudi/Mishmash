package gtnhqol.hodgepodge.logic;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.zip.CRC32;

/**
 * The history files: their names (the same as Hodgepodge's, so a history can be copied over from 1.7.10), reading and
 * writing. The name cleaning follows Hodgepodge's PathSanitizer (LGPL-3.0).
 */
public final class HistoryFiles {

    private static final Pattern NON_PORTABLE_CHARS = Pattern.compile(
            "[/\\x00" + "/:\\x00" + "<>:\"/\\\\|?*\\x00-\\x1F" + "\\p{Cs}" + "\\p{Cc}\\p{Cf}\\p{Co}\\p{Zl}\\p{Zp}" + "]");
    private static final Pattern UNICODE_SPACES = Pattern.compile("\\p{Zs}+");
    /** Windows maps these names to devices, even with an extension. */
    private static final Pattern WINDOWS_RESERVED_NAME = Pattern
            .compile("(CON|PRN|AUX|NUL|(COM|LPT)[0-9\\u00B9\\u00B2\\u00B3])(\\..*)?", Pattern.CASE_INSENSITIVE);
    private static final Pattern TRAILING_SPACE_OR_DOT = Pattern.compile("[ .](?=[ .]*$)");
    private static final int MAX_NAME_BYTES = 255;

    private HistoryFiles() {
    }

    /** The file name for a world folder or a server list name. */
    public static String fileName(String name) {
        // the hash keeps two names that clean up to the same text apart
        return sanitize(name + "-" + shortHash(name) + ".txt");
    }

    /**
     * The name a server's history goes by: its name in the server list. Addresses that are not in the list all get the
     * same default name, so those are told apart by address and one server never sees what was typed on another.
     */
    public static String serverName(String name, String address, String defaultName) {
        if (name.isBlank() || name.equals(defaultName) || name.equals("Minecraft Server")) return name + " " + address;
        return name;
    }

    /** {@link #fileName} inside {@code folder}, also when the system's file name encoding can't hold the name. */
    public static Path file(Path folder, String name) {
        String fileName = fileName(name);
        try {
            return folder.resolve(fileName);
        } catch (InvalidPathException e) {
            // a C or POSIX locale: the hash still keeps such names apart
            return folder.resolve(fileName.replaceAll("[^\\x20-\\x7E]", "-"));
        }
    }

    static String shortHash(String text) {
        CRC32 crc = new CRC32();
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        crc.update(bytes, 0, bytes.length);
        return String.format("%04x", crc.getValue() & 0xFFFFL);
    }

    static String sanitize(String input) {
        String name = UNICODE_SPACES.matcher(input).replaceAll(" ");
        name = NON_PORTABLE_CHARS.matcher(name).replaceAll("-");
        name = truncateKeepingExtension(name);
        name = WINDOWS_RESERVED_NAME.matcher(name).matches() ? truncateKeepingExtension("-" + name) : name;
        return TRAILING_SPACE_OR_DOT.matcher(name).replaceAll("-");
    }

    private static String truncateKeepingExtension(String name) {
        // separators are already replaced, so the last dot starts the extension
        int dot = name.lastIndexOf('.');
        if (dot < 0) return truncateUtf8(name, MAX_NAME_BYTES);
        String extension = name.substring(dot);
        int baseBytes = MAX_NAME_BYTES - extension.getBytes(StandardCharsets.UTF_8).length;
        if (baseBytes < 0) return truncateUtf8(name, MAX_NAME_BYTES);
        return truncateUtf8(name.substring(0, dot), baseBytes) + extension;
    }

    private static String truncateUtf8(String name, int maxBytes) {
        ByteBuffer bytes = ByteBuffer.allocate(maxBytes);
        StandardCharsets.UTF_8.newEncoder().encode(CharBuffer.wrap(name), bytes, true);
        bytes.flip();
        return StandardCharsets.UTF_8.decode(bytes).toString();
    }

    /** The last {@code keep} lines of the file that are not longer than {@code maxLength}; empty if there is no file. */
    public static List<String> load(Path file, int keep, int maxLength) throws IOException {
        if (!Files.isRegularFile(file)) return new ArrayList<>();
        ArrayDeque<String> last = new ArrayDeque<>();
        // decoded leniently, so that one bad byte does not cost the whole history
        new String(Files.readAllBytes(file), StandardCharsets.UTF_8).lines()
                .filter(line -> line.length() <= maxLength)
                .forEach(line -> {
                    if (last.size() == keep) last.removeFirst();
                    last.addLast(line);
                });
        return new ArrayList<>(last);
    }

    /** Writes the last {@code keep} entries, replacing the file in one step where the file system allows it. */
    public static void save(Path file, List<String> entries, int keep) throws IOException {
        StringBuilder text = new StringBuilder();
        for (String entry : entries.subList(Math.max(0, entries.size() - keep), entries.size())) {
            text.append(entry).append(System.lineSeparator());
        }
        Path folder = file.toAbsolutePath().getParent();
        Files.createDirectories(folder);
        Path temporary = Files.createTempFile(folder, "history", ".tmp");
        try {
            Files.write(temporary, text.toString().getBytes(StandardCharsets.UTF_8));
            try {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporary);
        }
    }
}
