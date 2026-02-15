package testTask.noteApp.mapper;

import java.util.Set;
import java.util.stream.Collectors;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import testTask.noteApp.config.MapperConfig;
import testTask.noteApp.dto.NoteCreateRequestDto;
import testTask.noteApp.dto.NoteDetailsDto;
import testTask.noteApp.dto.NoteShortDto;
import testTask.noteApp.dto.NoteUpdateRequestDto;
import testTask.noteApp.model.Note;

@Mapper(config = MapperConfig.class)
public interface NoteMapper {

    NoteShortDto toShortDto(Note note);

    @Mapping(target = "tags", source = "tags")
    NoteDetailsDto toDto(Note note);

    @Mapping(target = "tags", source = "tags")
    Note toModel(NoteCreateRequestDto noteCreateReqDto);

    @Mapping(target = "tags", source = "tags")
    void updateModel(NoteUpdateRequestDto updateRequestDto, @MappingTarget Note note);

    default Set<Note.TagName> mapTagsToStrings(Set<String> tags) {
        if (tags == null) {
            return null;
        }
        return tags.stream()
                .map(Note.TagName::fromString)
                .collect(Collectors.toSet());
    }

    default Set<String> mapStringsToTags(Set<Note.TagName> tags) {
        if (tags == null) {
            return null;
        }
        return tags
                .stream()
                .map(Note.TagName::name)
                .collect(Collectors.toSet());
    }
}
