package dev.abykov.moviecatalog.infrastructure.http.error;

public class UnsupportedMediaTypeException extends HttpException {

    public UnsupportedMediaTypeException(String message) {
        super(415, message);
    }
}
