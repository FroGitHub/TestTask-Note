package testTask.noteApp.repository;

import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import testTask.noteApp.model.Note;

@Repository
public interface NoteRepository extends MongoRepository<Note, String> {
    Page<Note> findAll(Pageable pageable);

    Optional<Note> findByTitle(String title);

    @Query("{ 'tags': { $in: ?0 } }")
    Page<Note> findByTagsIn(Set<Note.TagName> tags, Pageable pageable);
}
