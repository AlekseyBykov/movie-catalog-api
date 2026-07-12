package dev.abykov.moviecatalog.infrastructure.http.error;

public abstract class HttpException extends RuntimeException {

    private final int status;

    protected HttpException(
            int status,
            String message
    ) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
