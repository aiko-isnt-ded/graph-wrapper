package exceptions;

/*
Everything that can go wrong with a RELATIONSHIP:
    NOT_FOUND      -> used a relationship that doesn't exist   e.g. getWeight("A", "Z")
    INVALID_WEIGHT -> the weight is NaN or Infinity                e.g. addRelationship("A", "B", 0.0 / 0.0)
    INVALID_DISTANCE -> the weight can't be used as a distance     e.g. Dijkstra over a negative weight,
                        (negative, or 0 when using Weighting.INVERSE)
    INVALID_TYPE   -> the relationship type is null or blank       e.g. setRelationshipType("A", "B", " ")
*/

public class RelationshipException extends GraphException {

    // ====================
    // Possible reasons
    // ====================

    public enum Reason {NOT_FOUND, INVALID_WEIGHT, INVALID_DISTANCE, INVALID_TYPE}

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

    public static RelationshipException invalidType(Object origin, Object destination, String type) {
        return new RelationshipException(Reason.INVALID_TYPE, origin, destination,
                "Invalid type for " + origin + " -> " + destination + ": '" + type + "' (cannot be null or blank)");
    }

    // Dijkstra only works with distances >= 0
    public static RelationshipException invalidDistance(Object origin, Object destination, double weight) {
        return new RelationshipException(Reason.INVALID_DISTANCE, origin, destination,
                "Weight of " + origin + " -> " + destination + " can't be used as a distance: " + weight
                + " (must be >= 0, or > 0 with Weighting.INVERSE)");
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