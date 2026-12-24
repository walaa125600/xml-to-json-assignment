package com.ejada.assignment;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Map;

/**
 * Usage (from the part1-plain-java folder):
 *   java -cp out com.ejada.assignment.Main                                  -> DecisionFlowId and SCORE
 *   java -cp out com.ejada.assignment.Main DecisionFlowId SCORE RISK_GRADE   -> any attributes
 *   java -cp out com.ejada.assignment.Main other.xml DecisionFlowId          -> another XML file
 */
public class Main {

    public static void main(String[] args) throws Exception {
        Path xmlFile = Path.of("XMLResponseData.xml");
        String[] attributes = args;
        if (args.length > 0 && args[0].toLowerCase().endsWith(".xml")) {
            xmlFile = Path.of(args[0]);
            attributes = Arrays.copyOfRange(args, 1, args.length);
        }
        if (attributes.length == 0) {
            attributes = new String[]{"DecisionFlowId", "SCORE"};
        }

        Map<String, Object> json = new XmlToJsonConverter().convertFile(xmlFile);
        System.out.println("===== JSON =====");
        System.out.println(JsonPrinter.toJson(json));

        JsonValueExtractor extractor = new JsonValueExtractor(json);
        System.out.println("===== Values =====");
        for (String attribute : attributes) {
            System.out.println(attribute + " = " + extractor.getAttributeValue(attribute).orElse("<not found>"));
        }
    }
}
