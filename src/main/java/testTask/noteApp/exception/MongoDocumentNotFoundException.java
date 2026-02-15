package testTask.noteApp.exception;

public class MongoDocumentNotFoundException extends RuntimeException {
    public MongoDocumentNotFoundException(String message) {
        super(message);
    }
}
