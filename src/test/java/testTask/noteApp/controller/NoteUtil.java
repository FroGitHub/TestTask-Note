package testTask.noteApp.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import testTask.noteApp.model.Note;
import testTask.noteApp.repository.NoteRepository;

import java.util.Arrays;
import java.util.List;
@Component
public class NoteUtil {
    private final NoteRepository noteRepository;
    private final ObjectMapper objectMapper;

    @Autowired
    public NoteUtil(NoteRepository noteRepository) {
        this.noteRepository = noteRepository;
        this.objectMapper = new ObjectMapper();

        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    /*
    String json = """
        [
            {"title":"Meeting","text":"Discuss project","created":"2026-02-15","tags":["BUSINESS"]}
        ]
        """;
     */

    public void insertAll(String json) {
        try {
            Note[] notes = objectMapper.readValue(json, Note[].class);
            noteRepository.saveAll(Arrays.asList(notes));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteAll() {
        noteRepository.deleteAll();
    }

    public String insertAndReturnId(String json) {
        try {
            Note note = objectMapper.readValue(json, Note.class);
            Note saved = noteRepository.save(note);
            return saved.getId();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
