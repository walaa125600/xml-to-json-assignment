package com.ejada.assignment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Retrieves values from the JSON object produced by {@link XmlToJsonConverter}.
 */
public class JsonValueExtractor {

    private final Map<String, Object> root;

    public JsonValueExtractor(Map<String, Object> root) {
        if (root == null) {
            throw new IllegalArgumentException("JSON root must not be null");
        }
        this.root = root;
    }

    /**
     * Returns the value of any attribute in the response.
     * <p>
     * It first looks for a field with that name (for example "DecisionFlowId").
     * If there is none, it looks for a Name/Value pair whose Name matches
     * (for example "SCORE" inside ResultOutput).
     */
    public Optional<String> getAttributeValue(String attribute) {
        Optional<String> direct = getFirstValueByKey(attribute);
        return direct.isPresent() ? direct : getValueByName(attribute);
    }

    /** Returns the first value found for a field name, searching the whole JSON object. */
    public Optional<String> getFirstValueByKey(String key) {
        List<String> values = getAllValuesByKey(key);
        return values.isEmpty() ? Optional.empty() : Optional.of(values.get(0));
    }

    /** Returns every value found for a field name, in document order. */
    public List<String> getAllValuesByKey(String key) {
        requireText(key, "key");
        List<String> values = new ArrayList<>();
        collectByKey(root, key, values);
        return values;
    }

    /** Returns the "Value" of the object whose "Name" equals the given name (e.g. SCORE -> 301). */
    public Optional<String> getValueByName(String name) {
        requireText(name, "name");
        return findValueByName(root, name);
    }

    private void collectByKey(Object node, String key, List<String> values) {
        if (node instanceof Map) {
            for (Map.Entry<?, ?> entry : ((Map<?, ?>) node).entrySet()) {
                if (entry.getKey().equals(key) && entry.getValue() instanceof String) {
                    values.add((String) entry.getValue());
                }
                collectByKey(entry.getValue(), key, values);
            }
        } else if (node instanceof List) {
            for (Object item : (List<?>) node) {
                collectByKey(item, key, values);
            }
        }
    }

    private Optional<String> findValueByName(Object node, String name) {
        if (node instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) node;
            if (name.equals(map.get("Name")) && map.get("Value") instanceof String) {
                return Optional.of((String) map.get("Value"));
            }
            for (Object child : map.values()) {
                Optional<String> found = findValueByName(child, name);
                if (found.isPresent()) {
                    return found;
                }
            }
        } else if (node instanceof List) {
            for (Object item : (List<?>) node) {
                Optional<String> found = findValueByName(item, name);
                if (found.isPresent()) {
                    return found;
                }
            }
        }
        return Optional.empty();
    }

    private static void requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " must not be empty");
        }
    }
}
