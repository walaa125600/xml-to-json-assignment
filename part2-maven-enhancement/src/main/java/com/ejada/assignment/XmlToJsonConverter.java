package com.ejada.assignment;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Converts an XML document into a Jackson JSON object.
 *
 * Rules:
 * - Namespace prefixes are dropped (soap:Envelope becomes "Envelope").
 * - An element that holds only text becomes a string value.
 * - An empty element becomes an empty string.
 * - Repeated sibling elements with the same name become a JSON array.
 * - XML attributes (except xmlns declarations) are kept with an "@" prefix.
 */
public class XmlToJsonConverter {

    private static final JsonNodeFactory FACTORY = JsonNodeFactory.instance;
    private static final ObjectMapper MAPPER = new ObjectMapper();

    /** Converts an XML string into a JSON object. */
    public ObjectNode convert(String xml) {
        if (xml == null || xml.isBlank()) {
            throw new IllegalArgumentException("XML input must not be empty");
        }
        try {
            Document document = newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
            Element root = document.getDocumentElement();
            ObjectNode result = FACTORY.objectNode();
            result.set(nameOf(root), toJson(root));
            return result;
        } catch (Exception e) {
            throw new XmlConversionException("Could not convert XML to JSON: " + e.getMessage(), e);
        }
    }

    /** Reads an XML file from disk and converts it into a JSON object. */
    public ObjectNode convertFile(Path xmlFile) throws IOException {
        return convert(Files.readString(xmlFile, StandardCharsets.UTF_8));
    }

    /** Reads an XML file from the classpath and converts it into a JSON object. */
    public ObjectNode convertResource(String resourceName) throws IOException {
        try (InputStream in = XmlToJsonConverter.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (in == null) {
                throw new IOException("Resource not found on classpath: " + resourceName);
            }
            return convert(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    /** Pretty-prints a JSON node. */
    public static String toPrettyString(JsonNode node) {
        try {
            return MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(node);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private JsonNode toJson(Element element) {
        ObjectNode object = FACTORY.objectNode();

        NamedNodeMap attributes = element.getAttributes();
        for (int i = 0; i < attributes.getLength(); i++) {
            Attr attr = (Attr) attributes.item(i);
            String attrName = attr.getName();
            if (attrName.equals("xmlns") || attrName.startsWith("xmlns:")) {
                continue;
            }
            object.put("@" + localName(attrName), attr.getValue());
        }

        boolean hasChildElements = false;
        StringBuilder text = new StringBuilder();
        NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child.getNodeType() == Node.ELEMENT_NODE) {
                hasChildElements = true;
                Element childElement = (Element) child;
                addChild(object, nameOf(childElement), toJson(childElement));
            } else if (child.getNodeType() == Node.TEXT_NODE || child.getNodeType() == Node.CDATA_SECTION_NODE) {
                text.append(child.getNodeValue());
            }
        }

        String trimmedText = text.toString().trim();
        if (!hasChildElements && object.isEmpty()) {
            return FACTORY.textNode(trimmedText);
        }
        if (!trimmedText.isEmpty()) {
            object.put("#text", trimmedText);
        }
        return object;
    }

    private void addChild(ObjectNode parent, String name, JsonNode value) {
        JsonNode existing = parent.get(name);
        if (existing == null) {
            parent.set(name, value);
        } else if (existing.isArray()) {
            ((ArrayNode) existing).add(value);
        } else {
            ArrayNode array = FACTORY.arrayNode();
            array.add(existing);
            array.add(value);
            parent.set(name, array);
        }
    }

    private static String nameOf(Element element) {
        String local = element.getLocalName();
        return local != null ? local : localName(element.getTagName());
    }

    private static String localName(String qualifiedName) {
        int colon = qualifiedName.indexOf(':');
        return colon >= 0 ? qualifiedName.substring(colon + 1) : qualifiedName;
    }

    private static DocumentBuilder newDocumentBuilder() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        // Protect against XXE attacks
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setExpandEntityReferences(false);
        DocumentBuilder builder = factory.newDocumentBuilder();
        // Report parse errors only through the thrown exception, not on stderr
        builder.setErrorHandler(new org.xml.sax.helpers.DefaultHandler() {
            @Override
            public void fatalError(org.xml.sax.SAXParseException e) throws org.xml.sax.SAXException {
                throw e;
            }
        });
        return builder;
    }
}
