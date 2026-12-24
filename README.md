# EJADA Automation Assignment - XML to JSON

Converts the provided XML response (XMLResponseData.xml) to a JSON object and gets the value of any attribute from it.

Examples from the assignment:

- DecisionFlowId -> 12
- SCORE -> 301

## Structure

- `part1-plain-java` - the solution in plain Java (JDK only, no libraries).
- `part2-maven-enhancement` - the same solution as a Maven project, using Jackson and JUnit.

## Part 1 - Plain Java

```
cd part1-plain-java
javac -d out $(find src -name "*.java")
java -cp out com.ejada.assignment.XmlToJsonTest
java -cp out com.ejada.assignment.Main
java -cp out com.ejada.assignment.Main RISK_GRADE BUREAU_SCORE status
```

## Part 2 - Maven (enhancement)

The task only asked for Java methods, so part 1 covers the requirement. I also added a Maven version because Java doesn't have a built-in JSON object, so here I used Jackson which is the common JSON library, and Maven takes care of downloading it and JUnit. This way the project runs with one command and the tests can run with `mvn test` (or in a CI pipeline).

```
cd part2-maven-enhancement
mvn test
mvn -q compile exec:java
mvn -q compile exec:java -Dexec.args="RISK_GRADE BUREAU_SCORE status"
```

## How the lookup works

`getAttributeValue(name)` first searches the JSON for a field with this name (like DecisionFlowId or status). If it doesn't find one, it looks for a ResultOutput where Name equals the given name and returns its Value (like SCORE or RISK_GRADE). If nothing is found it returns an empty Optional.
