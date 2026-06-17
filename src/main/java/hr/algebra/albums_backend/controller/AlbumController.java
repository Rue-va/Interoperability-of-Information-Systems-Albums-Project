package hr.algebra.albums_backend.controller;

import hr.algebra.albums_backend.model.Album;
import hr.algebra.albums_backend.repository.AlbumRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/albums")
@CrossOrigin(origins = "*")
public class AlbumController {

    @Autowired
    private AlbumRepository albumRepository;

    // GET all albums
    @GetMapping
    public List<Album> getAllAlbums() {
        return albumRepository.findAll();
    }

    // GET album by ID
    @GetMapping("/{id}")
    public ResponseEntity<Album> getAlbumById(@PathVariable Long id) {
        return albumRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST create new album
    @PostMapping
    public ResponseEntity<Album> createAlbum(@RequestBody Album album) {
        Album saved = albumRepository.save(album);
        return ResponseEntity.ok(saved);
    }

    // PUT update existing album
    @PutMapping("/{id}")
    public ResponseEntity<Album> updateAlbum(@PathVariable Long id,
                                             @RequestBody Album album) {
        return albumRepository.findById(id)
                .map(existing -> {
                    existing.setUserId(album.getUserId());
                    existing.setTitle(album.getTitle());
                    return ResponseEntity.ok(albumRepository.save(existing));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE album
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAlbum(@PathVariable Long id) {
        if (albumRepository.existsById(id)) {
            albumRepository.deleteById(id);
            return ResponseEntity.ok().<Void>build();
        }
        return ResponseEntity.notFound().build();
    }

    // Import albums from JSONPlaceholder into local DB
    @PostMapping("/import")
    public ResponseEntity<?> importFromJsonPlaceholder() {
        try {
            org.springframework.web.client.RestTemplate restTemplate =
                    new org.springframework.web.client.RestTemplate();
            String url = "https://jsonplaceholder.typicode.com/albums";
            Album[] albums = restTemplate.getForObject(url, Album[].class);

            if (albums != null) {
                albumRepository.deleteAll();
                for (Album album : albums) {
                    album.setId(null);
                    albumRepository.save(album);
                }
                return ResponseEntity.ok(java.util.Map.of(
                        "message", "Imported " + albums.length + " albums from JSONPlaceholder",
                        "count", albums.length
                ));
            }
            return ResponseEntity.badRequest().body("No data returned");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}