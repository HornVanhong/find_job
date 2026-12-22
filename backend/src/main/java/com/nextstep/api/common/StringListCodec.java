package com.nextstep.api.common;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public final class StringListCodec {
    private static final String DELIMITER = "\n";

    private StringListCodec() {
    }

    public static String encode(List<String> items) {
        if (items == null || items.isEmpty()) {
            return "";
        }
        return items.stream()
                .filter(item -> item != null && !item.isBlank())
                .map(item -> item.replace("\r", " ").replace("\n", " ").trim())
                .collect(Collectors.joining(DELIMITER));
    }

    public static List<String> decode(String raw) {
        if (raw == null || raw.isBlank()) {
            return Collections.emptyList();
        }
        return Arrays.stream(raw.split(DELIMITER))
                .map(String::trim)
                .filter(item -> !item.isEmpty())
                .toList();
    }
}
