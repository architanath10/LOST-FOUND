
package storage;

import model.FoundItem;
import model.Item;
import model.LostItem;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FileManager {

    private static final String FILE_NAME = "items.txt";
    private static final int FIELD_COUNT = 9;

    private final String filePath;

    private int skippedRecords = 0;
    private String lastError = "";

    public FileManager() {
        this(FILE_NAME);
    }

    // Allows a different file (used for testing)
    public FileManager(String filePath) {
        this.filePath = filePath;
    }

    public boolean saveItems(List<Item> items) {

        lastError = "";

        Path target = Paths.get(filePath).toAbsolutePath();
        Path temp = target.resolveSibling(target.getFileName() + ".tmp");

        try {

            StringBuilder content = new StringBuilder();

            for (Item item : items) {
                content.append(toRecord(item)).append(System.lineSeparator());
            }

            // Write to a temporary file first
            Files.write(temp, content.toString().getBytes(StandardCharsets.UTF_8));

            // Then replace the real file
            try {
                Files.move(temp, target,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }

            return true;

        } catch (IOException e) {

            lastError = "Could not save data: " + e.getMessage();

            try {
                Files.deleteIfExists(temp);
            } catch (IOException ignored) {
                // nothing more to do
            }

            return false;
        }
    }

    // Converts one item into one line of text
    private String toRecord(Item item) {

        return item.getId() + ","
                + escape(item.getItemType()) + ","
                + escape(item.getName()) + ","
                + escape(item.getCategory()) + ","
                + escape(item.getDescription()) + ","
                + escape(item.getLocation()) + ","
                + escape(item.getDate()) + ","
                + escape(item.getContactNumber()) + ","
                + escape(item.getStatus());
    }

    // Escapes special characters inside one field
    static String escape(String value) {

        if (value == null) {
            return "";
        }

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < value.length(); i++) {

            char c = value.charAt(i);

            switch (c) {
                case '\\':
                    sb.append("\\\\");
                    break;
                case ',':
                    sb.append("\\,");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                default:
                    sb.append(c);
            }
        }

        return sb.toString();
    }

    public ArrayList<Item> loadItems() {

        skippedRecords = 0;
        lastError = "";

        ArrayList<Item> items = new ArrayList<>();

        Path path = Paths.get(filePath).toAbsolutePath();

        // A missing data file is normal on the first run
        if (!Files.exists(path)) {
            return items;
        }

        String text;

        try {
            text = decode(Files.readAllBytes(path));
        } catch (IOException e) {
            lastError = "Could not read the data file: " + e.getMessage();
            backupFile(path);
            return items;
        }

        // Remove a possible byte-order mark
        if (text.startsWith("\uFEFF")) {
            text = text.substring(1);
        }

        Set<Integer> usedIds = new HashSet<>();

        for (String line : text.split("\\r\\n|\\r|\\n")) {

            if (line.trim().isEmpty()) {
                continue;
            }

            Item item = parseRecord(line);

            // Skip malformed records and duplicate IDs
            if (item == null || !usedIds.add(item.getId())) {
                skippedRecords++;
                continue;
            }

            items.add(item);
        }

        // Keep a copy of the original file so nothing is lost silently
        if (skippedRecords > 0) {
            backupFile(path);
        }

        return items;
    }

    // Reads UTF-8 text; falls back to the system charset for old files
    private String decode(byte[] bytes) {

        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(bytes))
                    .toString();

        } catch (CharacterCodingException e) {
            return new String(bytes, Charset.defaultCharset());
        }
    }

    // Copies the data file to <file>.bak
    private void backupFile(Path path) {

        try {
            Files.copy(path, path.resolveSibling(path.getFileName() + ".bak"),
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignored) {
            // backup is best-effort
        }
    }

    // Converts one line into an Item (returns null if the line is invalid)
    private Item parseRecord(String line) {

        List<String> f = splitFields(line);

        if (f.size() != FIELD_COUNT) {
            return null;
        }

        int id;

        try {
            id = Integer.parseInt(f.get(0).trim());
        } catch (NumberFormatException e) {
            return null;
        }

        if (id <= 0) {
            return null;
        }

        String type = f.get(1).trim().toUpperCase();
        String name = f.get(2).trim();
        String category = f.get(3);
        String description = f.get(4);
        String location = f.get(5);
        String date = f.get(6);
        String contact = f.get(7);
        String status = f.get(8).trim().toUpperCase();

        if (name.isEmpty()) {
            return null;
        }

        if (type.equals("LOST")) {

            if (!status.equals(Item.STATUS_LOST)
                    && !status.equals(Item.STATUS_RESOLVED)) {
                return null;
            }

            return new LostItem(id, name, category, description,
                    location, date, contact, status);
        }

        if (type.equals("FOUND")) {

            if (!status.equals(Item.STATUS_FOUND)
                    && !status.equals(Item.STATUS_CLAIMED)
                    && !status.equals(Item.STATUS_RETURNED)) {
                return null;
            }

            return new FoundItem(id, name, category, description,
                    location, date, contact, status);
        }

        return null;
    }

    // Splits a line at commas that are not escaped, and unescapes the fields
    static List<String> splitFields(String line) {

        List<String> fields = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (int i = 0; i < line.length(); i++) {

            char c = line.charAt(i);

            if (c == '\\' && i + 1 < line.length()) {

                char next = line.charAt(++i);

                if (next == 'n') {
                    current.append('\n');
                } else if (next == 'r') {
                    current.append('\r');
                } else {
                    current.append(next);   // \\ -> \   and   \, -> ,
                }

            } else if (c == ',') {

                fields.add(current.toString());
                current.setLength(0);

            } else {
                current.append(c);
            }
        }

        fields.add(current.toString());

        return fields;
    }

    public int getSkippedRecords() {
        return skippedRecords;
    }

    // Error message of the last load/save (empty if none)
    public String getLastError() {
        return lastError;
    }
}