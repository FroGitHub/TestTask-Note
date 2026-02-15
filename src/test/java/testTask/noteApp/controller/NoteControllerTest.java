package testTask.noteApp.controller;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import java.util.List;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import testTask.noteApp.dto.NoteCreateRequestDto;
import testTask.noteApp.dto.NoteGetByTagsRequestDto;
import testTask.noteApp.model.Note;

@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class NoteControllerTest {

    @LocalServerPort
    int port;

    @Autowired
    private NoteUtil noteUtil;

    @BeforeEach
    void setup() {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";
        noteUtil.deleteAll();
    }

    @AfterEach
    void cleanup() {
        noteUtil.deleteAll();
    }

    // ========================= GET ALL =========================

    @Test
    @DisplayName("GET /notes should return paged notes")
    void getNotes_shouldReturnPagedNotes() {
        noteUtil.insertAll("""
            [
                {"title":"Meeting1","text":"Discuss project","created":"2026-02-15","tags":["BUSINESS"]},
                {"title":"Meeting2","text":"Discuss project","created":"2026-02-13","tags":["BUSINESS"]}
            ]
        """);

        given()
                .queryParam("page", 0)
                .queryParam("size", 2)
                .when()
                .get("/api/v1/notes")
                .then()
                .statusCode(200)
                .body("content.size()", is(2))
                .body("content[0].title", equalTo("Meeting1"))
                .body("content[1].title", equalTo("Meeting2"));
    }

    // ========================= CREATE =========================

    @Test
    @DisplayName("POST /notes should create note and return 201")
    void createNote_shouldReturnCreatedNote() {
        NoteCreateRequestDto request = new NoteCreateRequestDto();
        request.setTitle("Title");
        request.setText("Text");

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/v1/notes")
                .then()
                .statusCode(201)
                .body("title", equalTo("Title"));
    }

    @Test
    @DisplayName("POST /notes should return 400 when validation fails")
    void createNote_shouldReturn400_whenValidationFails() {
        NoteCreateRequestDto request = new NoteCreateRequestDto();
        request.setTitle("Title");

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/v1/notes")
                .then()
                .statusCode(400);

        request.setText("Text");
        request.setTitle(null);

        given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                .post("/api/v1/notes")
                .then()
                .statusCode(400);
    }

    // ========================= GET BY ID =========================

    @Test
    @DisplayName("GET /notes/{id} should return note by id")
    void getNoteById_shouldReturnNote() {
        String id = noteUtil.insertAndReturnId("""
            {"title":"TestNote","text":"Some text","created":"2026-02-15","tags":["BUSINESS"]}
        """);

        given()
                .when()
                .get("/api/v1/notes/{id}", id)
                .then()
                .statusCode(200)
                .body("id", equalTo(id))
                .body("title", equalTo("TestNote"));
    }

    @Test
    @DisplayName("GET /notes/{id} should return 204 when not found")
    void getNoteById_shouldReturn204_whenNotFound() {
        given()
                .when()
                .get("/api/v1/notes/{id}", "unknown")
                .then()
                .statusCode(204);
    }

    // ========================= GET BY TITLE =========================

    @Test
    @DisplayName("GET /notes/byTitle should return note by title")
    void getNoteByTitle_shouldReturnNote() {
        noteUtil.insertAll("""
            [{"title":"UniqueTitle","text":"Some text","created":"2026-02-15","tags":["BUSINESS"]}]
        """);

        given()
                .queryParam("title", "UniqueTitle")
                .when()
                .get("/api/v1/notes/byTitle")
                .then()
                .statusCode(200)
                .body("title", equalTo("UniqueTitle"));
    }

    // ========================= UPDATE =========================

    @Test
    @DisplayName("PUT /notes/{id} should update note")
    void updateNote_shouldUpdateNote() {
        String id = noteUtil.insertAndReturnId("""
            {"title":"OldTitle","text":"Old text","created":"2026-02-15","tags":["BUSINESS"]}
        """);

        given()
                .contentType(ContentType.JSON)
                .body("""
                {"title":"NewTitle","text":"New text"}
            """)
                .when()
                .put("/api/v1/notes/{id}", id)
                .then()
                .statusCode(200)
                .body("title", equalTo("NewTitle"));
    }

    // ========================= DELETE =========================

    @Test
    @DisplayName("DELETE /notes/{id} should return 204")
    void deleteNote_shouldReturn204() {
        String id = noteUtil.insertAndReturnId("""
            {"title":"ToDelete","text":"Delete me","created":"2026-02-15","tags":["BUSINESS"]}
        """);

        given()
                .when()
                .delete("/api/v1/notes/{id}", id)
                .then()
                .statusCode(204);
    }

    // ========================= FILTER BY TAGS =========================

    @Test
    @DisplayName("POST /notes/byTags should return filtered notes")
    void getNotesByTags_shouldReturnFilteredNotes() {
        noteUtil.insertAll("""
            [
                {"title":"Note1","text":"Text1","created":"2026-02-15","tags":["BUSINESS"]},
                {"title":"Note2","text":"Text2","created":"2026-02-14","tags":["PERSONAL"]},
                {"title":"Note3","text":"Text3","created":"2026-02-13","tags":["BUSINESS","PERSONAL"]}
            ]
        """);

        NoteGetByTagsRequestDto request = new NoteGetByTagsRequestDto();
        request.setTags(List.of(Note.TagName.BUSINESS.name()));

        given()
                .contentType(ContentType.JSON)
                .queryParam("page", 0)
                .queryParam("size", 10)
                .body(request)
                .when()
                .post("/api/v1/notes/byTags")
                .then()
                .statusCode(200)
                .body("content.size()", equalTo(2));
    }

    // ========================= STATS =========================

    @Test
    @DisplayName("GET /notes/stats/{id} should return word statistics")
    void getTextStats_shouldReturnWordStats() {
        String id = noteUtil.insertAndReturnId("""
            {"title":"StatNote","text":"word word test","created":"2026-02-15","tags":["BUSINESS"]}
        """);

        given()
                .when()
                .get("/api/v1/notes/stats/{id}", id)
                .then()
                .statusCode(200)
                .body("word", equalTo(2))
                .body("test", equalTo(1));
    }
}
