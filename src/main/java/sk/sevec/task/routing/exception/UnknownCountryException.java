package sk.sevec.task.routing.exception;

public class UnknownCountryException extends RuntimeException {
    public UnknownCountryException(String cca3) {
        super("Unknown country code: %s".formatted(cca3));
    }
}
