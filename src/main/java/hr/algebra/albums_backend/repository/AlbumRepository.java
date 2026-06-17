package hr.algebra.albums_backend.repository;

import hr.algebra.albums_backend.model.Album;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlbumRepository extends JpaRepository<Album, Long> {

    // Find albums where title contains the search term (case-insensitive)
    List<Album> findByTitleContainingIgnoreCase(String title);
}