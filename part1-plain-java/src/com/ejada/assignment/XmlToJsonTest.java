package com.ejada.assignment;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Simple self-checking tests written in plain Java (no test framework needed).
 * Run: java -cp out com.ejada.assignment.XmlToJsonTest
 */
public class XmlToJsonTest {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        Map<String, Object> json = new XmlToJsonConverter().convertFile(Path.of("XMLResponseData.xml"));
        JsonValueExtractor extractor = new JsonValueExtractor(json);

        // Required examples from the assignment
        check("DecisionFlowId = 12", "12", extractor.getAttributeValue("DecisionFlowId").orElse(null));
        check("SCORE = 301", "301", extractor.getAttributeValue("SCORE").orElse(null));

        // Any attribute
        check("status = Success", "Success", extractor.getAttributeValue("status").orElse(null));
        check("DecisionLogId", "4a0544bb-6c8d-4995-8e04-b389d34908a4", extractor.getAttributeValue("DecisionLogId").orElse(null));
        check("BUREAU_SCORE = 678", "678", extractor.getAttributeValue("BUREAU_SCORE").orElse(null));
        check("RISK_GRADE = 2", "2", extractor.getAttributeValue("RISK_GRADE").orElse(null));
        check("NonCreditCommitments = 7220", "7220", extractor.getAttributeValue("NonCreditCommitments").orElse(null));
        check("Unknown attribute is empty", Optional.empty(), extractor.getAttributeValue("DoesNotExist"));

        // JSON structure
        check("Namespace prefix removed", true, json.containsKey("Envelope"));
        List<String> names = extractor.getAllValuesByKey("Name");
        check("11 DecisionSmartResults", 11, names.size());
        check("Empty element becomes \"\"", "", extractor.getAttributeValue("errormessage").orElse(null));

        // Negative cases
        checkThrows("Invalid XML is rejected", () -> new XmlToJsonConverter().convert("<a><b></a>"));
        checkThrows("Empty XML is rejected", () -> new XmlToJsonConverter().convert(" "));

        System.out.println();
        System.out.println("Tests run: " + (passed + failed) + ", Passed: " + passed + ", Failed: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void check(String name, Object expected, Object actual) {
        if (expected.equals(actual)) {
            passed++;
            System.out.println("PASS  " + name);
        } else {
            failed++;
            System.out.println("FAIL  " + name + " -> expected [" + expected + "] but was [" + actual + "]");
        }
    }

    private static void checkThrows(String name, Runnable action) {
        try {
            action.run();
            failed++;
            System.out.println("FAIL  " + name + " -> no exception thrown");
        } catch (RuntimeException e) {
            passed++;
            System.out.println("PASS  " + name);
        }
    }
}
