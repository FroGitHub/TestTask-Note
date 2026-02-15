package testTask.noteApp.model;

import java.time.LocalDate;
import java.util.Set;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "notes")
@NoArgsConstructor
@Data
public class Note {

    @Id
    private String id;
    @Indexed(unique = true)
    private String title;
    private LocalDate created;
    private String text;
    private Set<TagName> tags;

    public enum TagName {
        BUSINESS,
        PERSONAL,
        IMPORTANT;

        public static TagName fromString(String str) {
            if (str == null) return null;
            try {
                return TagName.valueOf(str.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("There is no tag with name: " + str);
            }
        }
    }

}
