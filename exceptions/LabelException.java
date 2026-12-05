package exceptions;

/*
Everything that can go wrong with a LABEL:
    INVALID_LABEL -> label is null or blank   e.g. setLabel("A", "  ")
*/

public class LabelException extends GraphException {

    // ====================
    // Possible reasons
    // ====================

    public enum Reason {INVALID_LABEL}

    // ====================
    // Attributes
    // ====================

    private final Reason reason;
    private final String label;

    // ====================
    // Constructor
    // ====================

    private LabelException(Reason reason, String label, String message) {
        super(message);
        this.reason = reason;
        this.label = label;
    }

    // ====================
    // Posible Exceptions
    // ====================

    public static LabelException invalid(String label) {
        return new LabelException(Reason.INVALID_LABEL, label,
                "Invalid label: '" + label + "' (labels cannot be null or blank)");
    }

    // ====================
    // Getters
    // ====================
    
    public Reason getReason() {
        return reason;
    }

    public String getLabel() {
        return label;
    }
}
