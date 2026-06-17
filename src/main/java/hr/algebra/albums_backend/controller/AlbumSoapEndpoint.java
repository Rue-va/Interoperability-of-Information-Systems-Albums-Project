package hr.algebra.albums_backend.controller;

import hr.algebra.albums_backend.model.Album;
import hr.algebra.albums_backend.repository.AlbumRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;
import org.w3c.dom.*;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.StringReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.List;

@Endpoint
public class AlbumSoapEndpoint {

    private static final String NAMESPACE =
            "http://algebra.hr/albums-soap";

    @Autowired
    private AlbumRepository albumRepository;

    @PayloadRoot(namespace = NAMESPACE, localPart = "searchAlbumsRequest")
    @ResponsePayload
    public Element searchAlbums(@RequestPayload Element request) throws Exception {

        // Step 1: Get search term from request
        String searchTerm = request
                .getElementsByTagNameNS("*", "searchTerm")
                .item(0).getTextContent().toLowerCase();

        // Step 2: Fetch all albums from DB and generate XML
        List<Album> allAlbums = albumRepository.findAll();
        String xmlContent = generateAlbumsXml(allAlbums);

        // Step 3: Validate XML with JAXB/XSD (Task 3)
        validateAlbumsXml(xmlContent);

        // Step 4: Use XPath to filter albums by search term
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document xmlDoc = builder.parse(
                new InputSource(new StringReader(xmlContent)));

        XPath xpath = XPathFactory.newInstance().newXPath();
        String expression = "//album[contains(" +
                "translate(title," +
                "'ABCDEFGHIJKLMNOPQRSTUVWXYZ'," +
                "'abcdefghijklmnopqrstuvwxyz')" +
                ",'" + searchTerm + "')]";
        NodeList matchingNodes = (NodeList) xpath.evaluate(
                expression, xmlDoc, XPathConstants.NODESET);

        // Step 5: Build SOAP response
        DocumentBuilder responseBuilder =
                DocumentBuilderFactory.newInstance().newDocumentBuilder();
        Document responseDoc = responseBuilder.newDocument();
        Element response = responseDoc.createElementNS(
                NAMESPACE, "searchAlbumsResponse");
        responseDoc.appendChild(response);

        for (int i = 0; i < matchingNodes.getLength(); i++) {
            Node albumNode = matchingNodes.item(i);
            Element albumEl = responseDoc.createElementNS(NAMESPACE, "albums");

            String id = ((Element) albumNode)
                    .getElementsByTagName("id").item(0).getTextContent();
            String userId = ((Element) albumNode)
                    .getElementsByTagName("userId").item(0).getTextContent();
            String title = ((Element) albumNode)
                    .getElementsByTagName("title").item(0).getTextContent();

            Element idEl = responseDoc.createElementNS(NAMESPACE, "id");
            idEl.setTextContent(id);
            Element userIdEl = responseDoc.createElementNS(NAMESPACE, "userId");
            userIdEl.setTextContent(userId);
            Element titleEl = responseDoc.createElementNS(NAMESPACE, "title");
            titleEl.setTextContent(title);

            albumEl.appendChild(idEl);
            albumEl.appendChild(userIdEl);
            albumEl.appendChild(titleEl);
            response.appendChild(albumEl);
        }

        return response;
    }

    // Generates an XML string from the list of albums
    private String generateAlbumsXml(List<Album> albums) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.newDocument();

        Element root = doc.createElement("albums");
        doc.appendChild(root);

        for (Album album : albums) {
            Element albumEl = doc.createElement("album");

            Element id = doc.createElement("id");
            id.setTextContent(String.valueOf(album.getId()));

            Element userId = doc.createElement("userId");
            userId.setTextContent(String.valueOf(album.getUserId()));

            Element title = doc.createElement("title");
            title.setTextContent(album.getTitle());

            albumEl.appendChild(id);
            albumEl.appendChild(userId);
            albumEl.appendChild(title);
            root.appendChild(albumEl);
        }

        // Convert Document to String
        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        StringWriter writer = new StringWriter();
        transformer.transform(new DOMSource(doc), new StreamResult(writer));
        return writer.toString();
    }

    // Task 3 — JAXB/XSD validation of the generated XML
    private void validateAlbumsXml(String xmlContent) throws Exception {
        javax.xml.validation.SchemaFactory schemaFactory =
                javax.xml.validation.SchemaFactory.newInstance(
                        javax.xml.XMLConstants.W3C_XML_SCHEMA_NS_URI);
        org.springframework.core.io.ClassPathResource xsdResource =
                new org.springframework.core.io.ClassPathResource(
                        "schemas/albums-list.xsd");
        javax.xml.validation.Schema schema =
                schemaFactory.newSchema(xsdResource.getURL());
        javax.xml.validation.Validator validator = schema.newValidator();

        List<String> errors = new ArrayList<>();
        validator.setErrorHandler(new org.xml.sax.ErrorHandler() {
            public void warning(org.xml.sax.SAXParseException e) {
                errors.add("WARNING: " + e.getMessage());
            }
            public void error(org.xml.sax.SAXParseException e) {
                errors.add("ERROR: " + e.getMessage());
            }
            public void fatalError(org.xml.sax.SAXParseException e) {
                errors.add("FATAL: " + e.getMessage());
            }
        });

        validator.validate(new javax.xml.transform.stream.StreamSource(
                new StringReader(xmlContent)));

        if (!errors.isEmpty()) {
            throw new RuntimeException("XML Validation failed: " + errors);
        }
    }
}