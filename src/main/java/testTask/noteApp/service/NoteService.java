package testTask.noteApp.service;

import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import testTask.noteApp.dto.*;

public interface NoteService {

    Page<NoteShortDto> getNotes(Pageable pageable);
    NoteDetailsDto getNote(String id);
    NoteDetailsDto getNoteByTitle(String title);
    NoteDetailsDto createNote(NoteCreateRequestDto noteCreateReqDto);
    NoteDetailsDto updateNote(String id, NoteUpdateRequestDto noteUpdateReqDto);
    void deleteNote(String id);
    Page<NoteShortDto> getNotesByTags(Pageable pageable, NoteGetByTagsRequestDto noteGetByTagsReqDto);
    Map<String, Long> getTextStatsById(String id);
}
