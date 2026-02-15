package testTask.noteApp.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.websocket.server.PathParam;
import java.util.Map;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import testTask.noteApp.dto.*;
import testTask.noteApp.service.NoteService;

@RestController
@RequestMapping("/api/v1/notes")
@AllArgsConstructor
@Tag(name = "Note endpoints")
public class NoteController {

    private final NoteService noteService;

    @Operation(summary = "Get all notes")
    @GetMapping
    public Page<NoteShortDto> getNotes(
            @PageableDefault(sort = "created",
                    direction = Sort.Direction.DESC)
            Pageable pageable) {

        return noteService.getNotes(pageable);
    }

    @Operation(summary = "Create a new note")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public NoteDetailsDto createNote(
            @Valid @RequestBody NoteCreateRequestDto noteCreateReqDto) {
        return noteService.createNote(noteCreateReqDto);
    }

    @Operation(summary = "Get note by id")
    @GetMapping("/{id}")
    public NoteDetailsDto getNote(@PathVariable String id) {
        return noteService.getNote(id);
    }

    @Operation(summary = "Get note by title")
    @GetMapping("/byTitle")
    public NoteDetailsDto getNoteByTitle(@PathParam("title") String title) {
        return noteService.getNoteByTitle(title);
    }

    @Operation(summary = "Update note")
    @PutMapping("/{id}")
    public NoteDetailsDto updateNote(@PathVariable String id,
            @Valid @RequestBody NoteUpdateRequestDto noteUpdateReqDto) {
        return noteService.updateNote(id, noteUpdateReqDto);
    }

    @Operation(summary = "Delete note")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteNote(@PathVariable String id) {
        noteService.deleteNote(id);
    }

    @Operation(summary = "Get note by tags")
    @PostMapping("/byTags")
    public Page<NoteShortDto> getNoteByTags(
            @PageableDefault(sort = "created",
                    direction = Sort.Direction.DESC)
            Pageable pageable,
            @RequestBody NoteGetByTagsRequestDto noteGetByTagsReqDto) {
        return noteService.getNotesByTags(pageable, noteGetByTagsReqDto);
    }

    @Operation(summary = "Get stats of note's text",
            description = "Get stats like Map<Word, WordNumber> ordered by number desc")
    @GetMapping("/stats/{id}")
    public Map<String, Long> getTextStats(@PathVariable String id) {
        return noteService.getTextStatsById(id);
    }


}
