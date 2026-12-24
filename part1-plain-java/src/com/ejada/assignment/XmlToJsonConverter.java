package com.ejada.assignment;

import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Converts XML into a JSON object using plain Java only (no external libraries).
 *
 * The JSON object is represented with standard Java types:
 *   JSON object -> Map<String, Object>   (LinkedHashMap keeps the XML order)
 *   JSON array  -> List<Object>
 *   JSON string -> String
 *
 * Rules:
 * - Namespace prefixes are dropped (soap:Envelope becomes "Envelope").
 * - An element that holds only text becomes a string value.
 * - An empty element becomes an empty string.
 * - Repeated sibling elements with the same name become a JSON array.
 * - XML attributes (except xmlns declarations) are kept with an "@" prefix.
 */
public class XmlToJsonConverter {

    /** Converts an XML string into a JSON object. */
    public Map<String, Object> convert(String xml) {
        if (xml == null || xml.isBlank()) {
            throw new IllegalArgumentException("XML input must not be empty");
        }
        try {
            Document document = newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
            Element root = document.getDocumentElement();
            Map<String, Object> result = new LinkedHashMap<>();
            result.put(nameOf(root), toJson(root));
            return result;
        } catch (Exception e) {
            throw new IllegalStateException("Could not convert XML to JSON: " + e.getMessage(), e);
        }
    }

    /** Reads an XML file and converts it into a JSON object. */
    public Map<String, Object> convertFile(Path xmlFile) throws IOException {
        return convert(Files.readString(xmlFile, StandardCharsets.UTF_8));
    }

    @SuppressWarnings("unchecked")
    private Object toJson(Element element) {
        Map<String, Object> object = new LinkedHashMap<>();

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
                String name = nameOf(childElement);
                Object value = toJson(childElement);
                Object existing = object.get(name);
                if (existing == null) {
                    object.put(name, value);
                } else if (existing instanceof List) {
                    ((List<Object>) existing).add(value);
                } else {
                    List<Object> array = new ArrayList<>();
                    array.add(existing);
                    array.add(value);
                    object.put(name, array);
                }
            } else if (child.getNodeType() == Node.TEXT_NODE || child.getNodeType() == Node.CDATA_SECTION_NODE) {
                text.append(child.getNodeValue());
            }
        }

        String trimmedText = text.toString().trim();
        if (!hasChildElements && object.isEmpty()) {
            return trimmedText;
        }
        if (!trimmedText.isEmpty()) {
            object.put("#text", trimmedText);
        }
        return object;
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
        builder.setErrorHandler(new DefaultHandler() {
            @Override
            public void fatalError(SAXParseException e) throws SAXException {
                throw e;
            }
        });
        return builder;
    }
}
