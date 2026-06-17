package hr.algebra.albums_backend.controller;

import hr.algebra.albums_backend.model.Album;
import hr.algebra.albums_backend.repository.AlbumRepository;
import hr.algebra.albums_backend.service.ValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/validate")
@CrossOrigin(origins = "*")
public class ValidationController {

    @Autowired
    private ValidationService validationService;

    @Autowired
    private AlbumRepository albumRepository;

    // POST with JSON body — validates then saves
    @PostMapping("/json")
    public ResponseEntity<?> createFromJson(@RequestBody String jsonContent) {
        // Step 1: Validate
        List<String> errors = validationService.validateJson(jsonContent);
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(errors);
        }
        // Step 2: Parse and save
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper =
                    new com.fasterxml.jackson.databind.ObjectMapper();
            Album album = mapper.readValue(jsonContent, Album.class);
            Album saved = albumRepository.save(album);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(List.of("Failed to parse JSON: " + e.getMessage()));
        }
    }

    // POST with XML body — validates then saves
    @PostMapping(value = "/xml", consumes = "application/xml")
    public ResponseEntity<?> createFromXml(@RequestBody String xmlContent) {
        // Step 1: Validate
        List<String> errors = validationService.validateXml(xmlContent);
        if (!errors.isEmpty()) {
            return ResponseEntity.badRequest().body(errors);
        }
        // Step 2: Parse and save
        try {
            javax.xml.parsers.DocumentBuilderFactory factory =
                    javax.xml.parsers.DocumentBuilderFactory.newInstance();
            org.w3c.dom.Document doc = factory.newDocumentBuilder()
                    .parse(new org.xml.sax.InputSource(
                            new java.io.StringReader(xmlContent)));
            Integer userId = Integer.parseInt(doc
                    .getElementsByTagName("userId")
                    .item(0).getTextContent());
            String title = doc
                    .getElementsByTagName("title")
                    .item(0).getTextContent();
            Album album = new Album(null, userId, title);
            Album saved = albumRepository.save(album);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(List.of("Failed to parse XML: " + e.getMessage()));
        }
    }
}

//this has two endpoints/validate/json and /validate/xml. Both follow
//the same pattern, first validate, if errors exist return HTTP 400
//with the error list to see exactly what's wrong.
//if validation passes, parse the content and save it to the database.