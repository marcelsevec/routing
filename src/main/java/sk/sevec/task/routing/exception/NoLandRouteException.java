package sk.sevec.task.routing.exception;

public class NoLandRouteException extends RuntimeException {
    public NoLandRouteException(String origin, String destination) {
        super("No land route between %s and %s".formatted(origin, destination));
    }
}
