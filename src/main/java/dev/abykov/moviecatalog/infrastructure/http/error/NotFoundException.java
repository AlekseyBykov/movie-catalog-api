package dev.abykov.moviecatalog.infrastructure.http.error;

public class NotFoundException extends HttpException {

    public NotFoundException(String message) {
        super(404, message);
    }
}
