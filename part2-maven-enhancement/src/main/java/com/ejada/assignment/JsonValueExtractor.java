package com.ejada.assignment;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Retrieves values from the JSON object produced by {@link XmlToJsonConverter}.
 */
public class JsonValueExtractor {

    private static final Pattern PATH_SEGMENT = Pattern.compile("^([^\\[]+)(?:\\[(\\d+)])?$");

    private final JsonNode root;

    public JsonValueExtractor(JsonNode root) {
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

    /** Returns the first value found for a field name, searching the whole JSON tree. */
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

    /**
     * Returns the "Value" of the object whose "Name" equals the given name,
     * for example getValueByName("SCORE") returns "301".
     */
    public Optional<String> getValueByName(String name) {
        return getValueByName("Name", name, "Value");
    }

    /** Generic version of {@link #getValueByName(String)} with custom field names. */
    public Optional<String> getValueByName(String nameField, String name, String valueField) {
        requireText(name, "name");
        return findValueByName(root, nameField, name, valueField);
    }

    /**
     * Returns the value at a dot-separated path; array items are selected with [index].
     * Example: "Envelope.Body.ProcessRequestResponse.Response.status"
     */
    public Optional<String> getValueByPath(String path) {
        requireText(path, "path");
        JsonNode current = root;
        for (String segment : path.split("\\.")) {
            Matcher matcher = PATH_SEGMENT.matcher(segment);
            if (!matcher.matches() || current == null || !current.isObject()) {
                return Optional.empty();
            }
            current = current.get(matcher.group(1));
            if (matcher.group(2) != null) {
                if (current == null || !current.isArray()) {
                    return Optional.empty();
                }
                current = current.get(Integer.parseInt(matcher.group(2)));
            }
        }
        return (current != null && current.isValueNode()) ? Optional.of(current.asText()) : Optional.empty();
    }

    private void collectByKey(JsonNode node, String key, List<String> values) {
        if (node.isObject()) {
            Iterator<Map.Entry<String, JsonNode>> fields = node.fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> field = fields.next();
                if (field.getKey().equals(key) && field.getValue().isValueNode()) {
                    values.add(field.getValue().asText());
                }
                collectByKey(field.getValue(), key, values);
            }
        } else if (node.isArray()) {
            for (JsonNode item : node) {
                collectByKey(item, key, values);
            }
        }
    }

    private Optional<String> findValueByName(JsonNode node, String nameField, String name, String valueField) {
        if (node.isObject()) {
            JsonNode nameNode = node.get(nameField);
            JsonNode valueNode = node.get(valueField);
            if (nameNode != null && nameNode.isValueNode() && name.equals(nameNode.asText())
                    && valueNode != null && valueNode.isValueNode()) {
                return Optional.of(valueNode.asText());
            }
            Iterator<JsonNode> children = node.elements();
            while (children.hasNext()) {
                Optional<String> found = findValueByName(children.next(), nameField, name, valueField);
                if (found.isPresent()) {
                    return found;
                }
            }
        } else if (node.isArray()) {
            for (JsonNode item : node) {
                Optional<String> found = findValueByName(item, nameField, name, valueField);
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
