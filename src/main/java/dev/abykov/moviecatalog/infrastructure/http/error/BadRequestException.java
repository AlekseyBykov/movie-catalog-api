package dev.abykov.moviecatalog.infrastructure.http.error;

public class BadRequestException extends HttpException {

    public BadRequestException(String message) {
        super(400, message);
    }
}
