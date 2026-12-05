package exceptions;

/*
Everything that can go wrong while READING or WRITING a CSV:
    IO_ERROR      -> file can't be opened / written           e.g. the file doesn't exist
    MALFORMED_ROW -> a row doesn't follow the template         e.g. 4 columns instead of 6, or empty origin
    INVALID_VALUE -> a cell can't be converted                 e.g. weight "abc"
*/

public class CsvException extends GraphException {

    public enum Reason {IO_ERROR, MALFORMED_ROW, INVALID_VALUE}

    private final Reason reason;
    private final int line; // 1-based line number, or -1 if it doesn't apply

    private CsvException(Reason reason, int line, String message, Throwable cause) {
        super(message, cause);
        this.reason = reason;
        this.line = line;
    }

    public static CsvException io(Object path, Throwable cause) {
        return new CsvException(Reason.IO_ERROR, -1, "Could not read/write CSV: " + path, cause);
    }

    public static CsvException malformed(int line, String detail) {
        return new CsvException(Reason.MALFORMED_ROW, line, "Malformed row at line " + line + ": " + detail, null);
    }

    public static CsvException invalidValue(int line, String value, Throwable cause) {
        return new CsvException(Reason.INVALID_VALUE, line,
                "Invalid value at line " + line + ": '" + value + "'", cause);
    }

    public Reason getReason() {
        return reason;
    }

    public int getLine() {
        return line;
    }
}
