package dev.abykov.moviecatalog.infrastructure.http.error;

public class MethodNotAllowedException extends HttpException {

    public MethodNotAllowedException(String message) {
        super(405, message);
    }
}
