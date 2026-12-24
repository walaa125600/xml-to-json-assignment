package com.ejada.assignment;

import com.fasterxml.jackson.databind.node.ObjectNode;

import java.nio.file.Path;

/**
 * Command-line entry point.
 *
 * Usage:
 *   mvn -q compile exec:java                                  (uses the bundled XMLResponseData.xml)
 *   mvn -q compile exec:java -Dexec.args="path/to/file.xml DecisionFlowId SCORE"
 */
public class Main {

    private static final String DEFAULT_RESOURCE = "XMLResponseData.xml";

    public static void main(String[] args) throws Exception {
        XmlToJsonConverter converter = new XmlToJsonConverter();

        ObjectNode json;
        String[] attributes;
        if (args.length > 0 && args[0].toLowerCase().endsWith(".xml")) {
            json = converter.convertFile(Path.of(args[0]));
            attributes = java.util.Arrays.copyOfRange(args, 1, args.length);
        } else {
            json = converter.convertResource(DEFAULT_RESOURCE);
            attributes = args;
        }
        if (attributes.length == 0) {
            attributes = new String[]{"DecisionFlowId", "SCORE"};
        }

        System.out.println("===== JSON =====");
        System.out.println(XmlToJsonConverter.toPrettyString(json));

        JsonValueExtractor extractor = new JsonValueExtractor(json);
        System.out.println("===== Values =====");
        for (String attribute : attributes) {
            System.out.println(attribute + " = " + extractor.getAttributeValue(attribute).orElse("<not found>"));
        }
    }
}
