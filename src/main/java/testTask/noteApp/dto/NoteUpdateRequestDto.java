package testTask.noteApp.dto;

import java.util.Set;
import lombok.Data;

@Data
public class NoteUpdateRequestDto {
    private String title;
    private String text;
    private Set<String> tags;
}
