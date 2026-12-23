package com.cookie.runecore.pages;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertFalse;

/** O cliente crasha se um comando Set de .Text receber um Message em vez de String. */
class UiTextCommandsTest {

    private static final Pattern MESSAGE_TEXT_SET = Pattern.compile(
            "\\.Text\"\\s*,\\s*(Message\\.|\\w+\\.getDisplayName\\(\\)|\\w+\\.getDisplayDescription\\(\\))");

    @Test
    void textCommandsOnlyReceivePlainStrings() throws Exception {
        List<Path> sources = List.of(
                Path.of("src/main/java/com/cookie/runecore/pages/InventoryConceptPage.java"),
                Path.of("src/main/java/com/cookie/runecore/pages/GrimoireSelectionPage.java"),
                Path.of("src/main/java/com/cookie/runecore/systems/ui/RuneCoreHud.java"));
        for (Path source : sources) {
            String code = Files.readString(source);
            assertFalse(MESSAGE_TEXT_SET.matcher(code).find(),
                    "Comando .Text com Message em " + source + " (use UiText para converter em String)");
        }
    }
}
