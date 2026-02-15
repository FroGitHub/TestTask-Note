package testTask.noteApp.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.Set;
import lombok.Data;

@Data
public class NoteCreateRequestDto {
    @NotBlank(message = "Title should be not blank")
    private String title;
    @NotBlank(message = "Text should be not blank")
    private String text;
    private Set<String> tags;
}
