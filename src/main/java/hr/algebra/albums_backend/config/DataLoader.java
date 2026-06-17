package hr.algebra.albums_backend.config;

import hr.algebra.albums_backend.model.Album;
import hr.algebra.albums_backend.repository.AlbumRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner loadData(AlbumRepository repository) {
        return args -> {
            repository.save(new Album(null, 1, "quidem molestiae enim"));
            repository.save(new Album(null, 1, "sunt qui excepturi placeat culpa"));
            repository.save(new Album(null, 2, "omnis laborum odio"));
            repository.save(new Album(null, 2, "non esse culpa molestiae omnis sed optio"));
            repository.save(new Album(null, 3, "eaque aut omnis a"));
            repository.save(new Album(null, 3, "natus impedit quibusdam illo est"));
            repository.save(new Album(null, 4, "laborum qui soluta"));
            repository.save(new Album(null, 4, "beatae soluta recusandae"));
            repository.save(new Album(null, 5, "voluptate iusto quis nobis"));
            repository.save(new Album(null, 5, "ad voluptatem quam"));
        };
    }
}

//when the app starts,this automatically inserts 10 sample
//albums into the H2 database. This means that SOAP search and REST GET endpoints
//alwayss have data to work with even on a fresh start