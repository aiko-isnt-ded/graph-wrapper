package exceptions;

/*
General exception for EVERYTHING that can go wrong:
    - catch only node problems: catch (NodeException e)
    - catch only relationship problems: catch (RelationshipException e)
    - catch only label problems: catch (LabelException e)
    - catch only CSV problems: catch (CsvException e)
    - or catch all: catch (GraphException e)
*/

public class GraphException extends RuntimeException {

    public GraphException(String message) {
        super(message);
    }

    // Keeps the original error (e.g. an IOException) so it is not lost
    public GraphException(String message, Throwable cause) {
        super(message, cause);
    }
}
