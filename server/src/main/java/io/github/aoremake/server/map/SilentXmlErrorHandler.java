package io.github.aoremake.server.map;

import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

/* Manejador de errores del parser XML que no imprime nada:
   las advertencias se ignoran y los errores se relanzan para que read() los convierta. */
class SilentXmlErrorHandler implements ErrorHandler {

    @Override
    public void warning(SAXParseException exception) {
        // se ignora a propósito
    }

    @Override
    public void error(SAXParseException exception) throws SAXException {
        throw exception;
    }

    @Override
    public void fatalError(SAXParseException exception) throws SAXException {
        throw exception;
    }
}
