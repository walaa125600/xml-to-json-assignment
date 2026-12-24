package com.ejada.assignment;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class XmlToJsonConverterTest {

    private static ObjectNode json;
    private static JsonValueExtractor extractor;

    @BeforeClass
    public static void setUp() throws Exception {
        json = new XmlToJsonConverter().convertResource("XMLResponseData.xml");
        extractor = new JsonValueExtractor(json);
    }

    // ---- Required examples from the assignment ----

    @Test
    public void decisionFlowIdShouldBe12() {
        assertEquals("12", extractor.getAttributeValue("DecisionFlowId").orElseThrow());
    }

    @Test
    public void scoreShouldBe301() {
        assertEquals("301", extractor.getAttributeValue("SCORE").orElseThrow());
    }

    // ---- Any attribute ----

    @Test
    public void shouldRetrieveOtherDirectFields() {
        assertEquals("Success", extractor.getAttributeValue("status").orElseThrow());
        assertEquals("EFCreditDecisioningV2", extractor.getAttributeValue("requestType").orElseThrow());
        assertEquals("CallBureauSmart", extractor.getAttributeValue("commandType").orElseThrow());
        assertEquals("4a0544bb-6c8d-4995-8e04-b389d34908a4", extractor.getAttributeValue("DecisionLogId").orElseThrow());
        assertEquals("KnockOut_BUYO", extractor.getAttributeValue("DecisionFlowExternalReference").orElseThrow());
        assertEquals("3", extractor.getAttributeValue("DecisionFlowVersionNo").orElseThrow());
    }

    @Test
    public void shouldRetrieveOtherResultOutputValues() {
        assertEquals("APP_SC_0002", extractor.getAttributeValue("SCORECARD_MODEL_REF").orElseThrow());
        assertEquals("678", extractor.getAttributeValue("BUREAU_SCORE").orElseThrow());
        assertEquals("2", extractor.getAttributeValue("RISK_GRADE").orElseThrow());
        assertEquals("7220", extractor.getAttributeValue("NonCreditCommitments").orElseThrow());
    }

    @Test
    public void unknownAttributeShouldReturnEmpty() {
        assertEquals(Optional.empty(), extractor.getAttributeValue("DoesNotExist"));
    }

    // ---- JSON structure ----

    @Test
    public void namespacePrefixesShouldBeRemoved() {
        assertTrue(json.has("Envelope"));
        assertTrue(json.get("Envelope").has("Body"));
    }

    @Test
    public void repeatedElementsShouldBecomeAnArrayOf11Items() {
        JsonNode results = json.at("/Envelope/Body/ProcessRequestResponse/Response/responseData/Results"
                + "/ExecuteDecisionSmartResponse/ExecuteDecisionSmartResult/DecisionSmartResults");
        assertTrue(results.isArray());
        assertEquals(11, results.size());
        assertEquals("SCORE", results.get(2).get("ResultOutput").get("Name").asText());
        assertEquals("301", results.get(2).get("ResultOutput").get("Value").asText());
    }

    @Test
    public void shouldRetrieveValueByPath() {
        String base = "Envelope.Body.ProcessRequestResponse.Response.responseData.Results"
                + ".ExecuteDecisionSmartResponse.ExecuteDecisionSmartResult.";
        assertEquals("12", extractor.getValueByPath(base + "DecisionFlowId").orElseThrow());
        assertEquals("301", extractor.getValueByPath(base + "DecisionSmartResults[2].ResultOutput.Value").orElseThrow());
        assertFalse(extractor.getValueByPath(base + "DecisionSmartResults[99].ResultOutput.Value").isPresent());
    }

    @Test
    public void emptyElementShouldBecomeEmptyString() {
        assertEquals("", extractor.getAttributeValue("errormessage").orElseThrow());
    }

    @Test
    public void getAllValuesByKeyShouldReturnAllNames() {
        List<String> names = extractor.getAllValuesByKey("Name");
        assertEquals(11, names.size());
        assertEquals("SCORECARD_MODEL_REF", names.get(0));
        assertEquals("NonCreditCommitments", names.get(10));
    }

    @Test
    public void xmlAttributesShouldBeKeptWithAtPrefix() {
        ObjectNode result = new XmlToJsonConverter().convert("<a id=\"7\"><b>x</b></a>");
        assertEquals("7", result.get("a").get("@id").asText());
        assertEquals("x", result.get("a").get("b").asText());
    }

    // ---- Negative cases ----

    @Test(expected = XmlConversionException.class)
    public void invalidXmlShouldThrow() {
        new XmlToJsonConverter().convert("<a><b></a>");
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyXmlShouldThrow() {
        new XmlToJsonConverter().convert("  ");
    }

    @Test(expected = XmlConversionException.class)
    public void doctypeShouldBeRejectedToPreventXxe() {
        new XmlToJsonConverter().convert("<!DOCTYPE a [<!ENTITY x SYSTEM \"file:///etc/passwd\">]><a>&x;</a>");
    }
}
