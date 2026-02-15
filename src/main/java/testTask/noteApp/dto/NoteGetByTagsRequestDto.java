package testTask.noteApp.dto;

import java.util.List;
import lombok.Data;

@Data
public class NoteGetByTagsRequestDto {
    public List<String> tags;
}
