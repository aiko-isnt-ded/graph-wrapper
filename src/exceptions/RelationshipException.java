package exceptions;

/*
Everything that can go wrong with a RELATIONSHIP:
    NOT_FOUND      -> you used a relationship that doesn't exist   e.g. getWeight("A", "Z")
    INVALID_WEIGHT -> the weight is NaN or Infinity                e.g. addRelationship("A", "B", 0.0 / 0.0)
*/

public class RelationshipException extends GraphException {

    private static final long serialVersionUID = 1L;

    // ====================
    // Possible reasons
    // ====================

    public enum Reason {NOT_FOUND, INVALID_WEIGHT}

    // ====================
    // Attributes
    // ====================

    private final Reason reason;
    private final Object origin;
    private final Object destination;

    // ====================
    // Constructor
    // ====================

    private RelationshipException(Reason reason, Object origin, Object destination, String message) {
        super(message);
        this.reason = reason;
        this.origin = origin;
        this.destination = destination;
    }

    // ====================
    // Posible Exceptions
    // ====================

    public static RelationshipException notFound(Object origin, Object destination) {
        return new RelationshipException(Reason.NOT_FOUND, origin, destination,
                "Relationship does not exist: " + origin + " -> " + destination);
    }

    public static RelationshipException invalidWeight(Object origin, Object destination, double weight) {
        return new RelationshipException(Reason.INVALID_WEIGHT, origin, destination,
                "Invalid weight for " + origin + " -> " + destination + ": " + weight + " (must be a finite number)");
    }

    // ====================
    // Getters
    // ====================

    public Reason getReason() {
        return reason;
    }

    public Object getOrigin() {
        return origin;
    }

    public Object getDestination() {
        return destination;
    }
}
