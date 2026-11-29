package exceptions;

/*
General exception for EVERYTHING that can go wrong:
  - catch only node problems: catch (NodeException e)
  - catch only relationship problems: catch (RelationshipException e)
  - or catch all: catch (GraphException e)
*/

public class GraphException extends RuntimeException {

    public GraphException(String message) {
        super(message);
    }
}
