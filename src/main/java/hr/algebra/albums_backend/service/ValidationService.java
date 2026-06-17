package hr.algebra.albums_backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.xml.sax.SAXParseException;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class ValidationService {

    // Validate XML against the XSD schema
    public List<String> validateXml(String xmlContent) {
        List<String> errors = new ArrayList<>();
        try {
            SchemaFactory factory = SchemaFactory
                    .newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            ClassPathResource xsdResource =
                    new ClassPathResource("schemas/album.xsd");
            Schema schema = factory.newSchema(xsdResource.getURL());
            Validator validator = schema.newValidator();

            // Collect all errors instead of stopping at first one
            validator.setErrorHandler(new org.xml.sax.ErrorHandler() {
                public void warning(SAXParseException e) {
                    errors.add("WARNING: " + e.getMessage());
                }
                public void error(SAXParseException e) {
                    errors.add("ERROR: " + e.getMessage());
                }
                public void fatalError(SAXParseException e) {
                    errors.add("FATAL: " + e.getMessage());
                }
            });

            validator.validate(new StreamSource(new StringReader(xmlContent)));
        } catch (Exception e) {
            errors.add("Validation failed: " + e.getMessage());
        }
        return errors;
    }

    // Validate JSON against the JSON Schema
    public List<String> validateJson(String jsonContent) {
        List<String> errors = new ArrayList<>();
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonSchemaFactory factory = JsonSchemaFactory
                    .getInstance(SpecVersion.VersionFlag.V7);
            ClassPathResource schemaResource =
                    new ClassPathResource("schemas/album-schema.json");
            JsonSchema schema = factory.getSchema(
                    schemaResource.getURL().toURI());
            JsonNode jsonNode = mapper.readTree(jsonContent);
            Set<ValidationMessage> violations = schema.validate(jsonNode);
            for (ValidationMessage msg : violations) {
                errors.add(msg.getMessage());
            }
        } catch (Exception e) {
            errors.add("Validation failed: " + e.getMessage());
        }
        return errors;
    }
}