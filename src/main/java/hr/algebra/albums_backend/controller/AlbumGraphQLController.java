package hr.algebra.albums_backend.controller;

import hr.algebra.albums_backend.model.Album;
import hr.algebra.albums_backend.repository.AlbumRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Optional;

@Controller
public class AlbumGraphQLController {

    @Autowired
    private AlbumRepository albumRepository;

    // Query — get all albums
    @QueryMapping
    public List<Album> albums() {
        return albumRepository.findAll();
    }

    // Query — get single album by ID
    @QueryMapping
    public Optional<Album> album(@Argument Long id) {
        return albumRepository.findById(id);
    }

    // Mutation — create new album
    @MutationMapping
    public Album createAlbum(@Argument Integer userId,
                             @Argument String title) {
        Album album = new Album(null, userId, title);
        return albumRepository.save(album);
    }

    // Mutation — update existing album
    @MutationMapping
    public Album updateAlbum(@Argument Long id,
                             @Argument Integer userId,
                             @Argument String title) {
        return albumRepository.findById(id).map(existing -> {
            if (userId != null) existing.setUserId(userId);
            if (title != null) existing.setTitle(title);
            return albumRepository.save(existing);
        }).orElseThrow(() ->
                new RuntimeException("Album not found with id: " + id));
    }

    // Mutation — delete album, returns true if deleted
    @MutationMapping
    public Boolean deleteAlbum(@Argument Long id) {
        if (albumRepository.existsById(id)) {
            albumRepository.deleteById(id);
            return true;
        }
        return false;
    }
}