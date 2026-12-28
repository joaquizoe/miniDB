package joaquizoe.minidb.sql;

public enum TokenType {

    // SQL keywords
    SELECT,
    FROM,
    WHERE,
    AND,
    OR,
    INSERT,
    INTO,
    VALUES,
    CREATE,
    TABLE,
    DELETE,
    UPDATE,
    SET,
    DROP,

    // Data types
    INT,
    VARCHAR,

    // Symbols
    STAR,
    COMMA,
    SEMICOLON,
    LEFT_PARENTHESES,
    RIGHT_PARENTHESES,
    EQUALS,
    GREATER_THAN,
    LESS_THAN,
    NOT_EQUALS,
    GREATER_THAN_EQUALS,
    LESS_THAN_EQUALS,

    // Values and names
    IDENTIFIER,
    STRING,
    NUMBER,

    // Special
    EOF
}