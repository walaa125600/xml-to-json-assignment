# Part 1 - Plain Java

No build tool and no external libraries, only the JDK (11 or higher).

Classes:

- `XmlToJsonConverter` - parses the XML and builds the JSON object (Map / List / String).
- `JsonValueExtractor` - gets the value of any attribute from the JSON.
- `JsonPrinter` - prints the JSON object.
- `Main` - runs the conversion and prints the values.
- `XmlToJsonTest` - simple tests without a test framework.

## Run

```
cd part1-plain-java
javac -d out $(find src -name "*.java")

java -cp out com.ejada.assignment.XmlToJsonTest
java -cp out com.ejada.assignment.Main
java -cp out com.ejada.assignment.Main DecisionFlowId SCORE BUREAU_SCORE
```

Windows (PowerShell):

```
javac -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out com.ejada.assignment.Main
```

Output:

```
DecisionFlowId = 12
SCORE = 301
```
