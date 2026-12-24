# Part 2 - Maven version

This is an extra version of part 1. The assignment only asked for Java methods, but I wanted to add a Maven project because:

- Java has no built-in JSON object, so here I used Jackson instead of Maps and Lists.
- Maven downloads Jackson and JUnit automatically, no need to add jars manually.
- The tests are JUnit tests and run with `mvn test`, so they can be added to a CI pipeline easily.

The logic is the same as part 1.

## Requirements

- JDK 17+
- Maven

## Run

```
mvn test
mvn -q compile exec:java
mvn -q compile exec:java -Dexec.args="DecisionFlowId SCORE BUREAU_SCORE RISK_GRADE"
mvn -q compile exec:java -Dexec.args="path/to/file.xml DecisionFlowId"
```

## Classes

- `XmlToJsonConverter` - converts the XML to a Jackson `ObjectNode`. Namespace prefixes are removed, repeated elements become arrays and empty elements become "".
- `JsonValueExtractor` - `getAttributeValue`, `getFirstValueByKey`, `getAllValuesByKey`, `getValueByName`, `getValueByPath` (supports indexes like `DecisionSmartResults[2]`).
- `XmlConversionException` - thrown for invalid XML.
- `Main` - prints the JSON and the requested values.

## Tests

`XmlToJsonConverterTest` checks DecisionFlowId and SCORE, other fields and ResultOutput values, a missing attribute, the JSON structure, and invalid input (bad XML, empty input, DOCTYPE).
