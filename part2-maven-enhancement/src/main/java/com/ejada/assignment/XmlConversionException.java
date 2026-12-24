package com.ejada.assignment;

/** Thrown when the XML input cannot be parsed or converted. */
public class XmlConversionException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public XmlConversionException(String message, Throwable cause) {
        super(message, cause);
    }
}
