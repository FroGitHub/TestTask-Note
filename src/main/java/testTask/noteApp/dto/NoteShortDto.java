package testTask.noteApp.dto;

import java.time.LocalDate;

public record NoteShortDto(String title,
                           LocalDate created) {
}
