package testTask.noteApp.dto;

import java.util.Set;

public record NoteDetailsDto(String id,
                      String title,
                      String text,
                      Set<String> tags,
                      String created) {
}
