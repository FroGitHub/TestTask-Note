package testTask.noteApp.service.impl;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import testTask.noteApp.dto.*;
import testTask.noteApp.exception.MongoDocumentNotFoundException;
import testTask.noteApp.mapper.NoteMapper;
import testTask.noteApp.model.Note;
import testTask.noteApp.repository.NoteRepository;
import testTask.noteApp.service.NoteService;

@Service
@AllArgsConstructor
public class NoteServiceImpl implements NoteService {

    private NoteRepository noteRepository;
    private NoteMapper noteMapper;

    @Override
    public Page<NoteShortDto> getNotes(Pageable pageable) {
        Page<Note> notes = noteRepository.findAll(pageable);
        return notes.map(noteMapper::toShortDto);
    }

    @Override
    public NoteDetailsDto getNote(String id) {
        return noteRepository
                .findById(id)
                .map(noteMapper::toDto)
                .orElseThrow(() -> new MongoDocumentNotFoundException(
                        "[Get by id] Can't find note with id: " + id));
    }

    @Override
    public NoteDetailsDto getNoteByTitle(String title) {
        noteRepository.findByTitle(title);

        return noteRepository
                .findByTitle(title)
                .map(noteMapper::toDto)
                .orElseThrow(() -> new MongoDocumentNotFoundException(
                        "[Get by title] Can't find note with title: " + title));
    }

    @Override
    public NoteDetailsDto createNote(NoteCreateRequestDto noteCreateReqDto) {

        Note newNote = noteMapper.toModel(noteCreateReqDto);
        newNote.setCreated(LocalDate.now());

        return noteMapper.toDto(noteRepository.save(newNote));
    }

    @Override
    public NoteDetailsDto updateNote(String id, NoteUpdateRequestDto noteUpdateReqDto) {

        if (!noteRepository.existsById(id)) {
            throw new MongoDocumentNotFoundException(
                    "[Update] Can't find note with id: " + id);
        }

        Note noteToUpdate = noteRepository.findById(id).get();
        noteMapper.updateModel(noteUpdateReqDto, noteToUpdate);

        return noteMapper.toDto(noteRepository.save(noteToUpdate));
    }

    @Override
    public void deleteNote(String id) {
        if (!noteRepository.existsById(id)) {
            throw new MongoDocumentNotFoundException(
                    "[Delete] Can't find note with id: " + id);
        }
        noteRepository.deleteById(id);
    }

    @Override
    public Page<NoteShortDto> getNotesByTags(Pageable pageable,
                                             NoteGetByTagsRequestDto noteGetByTagsReqDto) {
        Set<Note.TagName> tags = noteGetByTagsReqDto
                .getTags().stream()
                .map(Note.TagName::valueOf)
                .collect(Collectors.toSet());

        Page<Note> byTagsIn = noteRepository.findByTagsIn(tags, pageable);

        return noteRepository.findByTagsIn(tags, pageable)
                .map(noteMapper::toShortDto);
    }

    @Override
    public Map<String, Long> getTextStatsById(String id) {

        String text = noteRepository
                .findById(id)
                .orElseThrow(() -> new MongoDocumentNotFoundException(
                        "[Get for stats] Can't find note with id: " + id))
                .getText();

        Map<String, Long> counts = Arrays.stream(text.split(" "))
                .collect(Collectors.toMap(
                        Function.identity(),
                        w -> 1L,
                        Long::sum
                ));

        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }
}
