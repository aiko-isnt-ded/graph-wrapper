package exceptions;

/*
Everything that can go wrong with a NODE:
    NOT_FOUND -> you used a node that doesn't exist    e.g. getTargets("Z")
    NULL_NODE -> you tried to add null as a node       e.g. addNode(null)
*/

public class NodeException extends GraphException {

    private static final long serialVersionUID = 1L;

    // ====================
    // Possible reasons
    // ====================

    public enum Reason {NOT_FOUND, NULL_NODE}

    // ====================
    // Attributes
    // ====================

    private final Reason reason;
    private final Object node; // node that caused the problem

    // ====================
    // Constructor
    // ====================

    private NodeException(Reason reason, Object node, String message) {
        super(message);
        this.reason = reason;
        this.node = node;
    }

    // ====================
    // Posible Exceptions
    // ====================

    public static NodeException notFound(Object node) {
        return new NodeException(Reason.NOT_FOUND, node, "Node does not exist: " + node);
    }

    public static NodeException nullNode() {
        return new NodeException(Reason.NULL_NODE, null, "Nodes cannot be null");
    }

    // ====================
    // Getters
    // ====================

    public Reason getReason() {
        return reason;
    }

    public Object getNode() {
        return node;
    }
}
