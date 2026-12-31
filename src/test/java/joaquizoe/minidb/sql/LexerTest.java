package joaquizoe.minidb.sql;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class LexerTest {

    @Test
    void tokenizeSelect() {
        Lexer lexer = new Lexer("SELECT * FROM Students;");
        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.SELECT, tokens.get(0).getType());
        assertEquals(TokenType.STAR, tokens.get(1).getType());
        assertEquals(TokenType.FROM, tokens.get(2).getType());
        assertEquals(TokenType.IDENTIFIER, tokens.get(3).getType());
        assertEquals(TokenType.SEMICOLON, tokens.get(4).getType());
        assertEquals(TokenType.EOF, tokens.get(5).getType());
    }

    @Test
    void tokenizeInsert() {
        Lexer lexer = new Lexer("INSERT INTO Students VALUES ('Alice', 20);");
        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.INSERT, tokens.get(0).getType());
        assertEquals(TokenType.INTO, tokens.get(1).getType());
        assertEquals(TokenType.IDENTIFIER, tokens.get(2).getType());
        assertEquals(TokenType.VALUES, tokens.get(3).getType());
        assertEquals(TokenType.LEFT_PARENTHESES, tokens.get(4).getType());
        assertEquals(TokenType.STRING, tokens.get(5).getType());
        assertEquals(TokenType.COMMA, tokens.get(6).getType());
        assertEquals(TokenType.NUMBER, tokens.get(7).getType());
        assertEquals(TokenType.RIGHT_PARENTHESES, tokens.get(8).getType());
        assertEquals(TokenType.SEMICOLON, tokens.get(9).getType());
        assertEquals(TokenType.EOF, tokens.get(10).getType());
    }

    @Test
    void tokenizeOperators() {
        Lexer lexer = new Lexer("age >= 18 AND age != 22");
        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.IDENTIFIER, tokens.get(0).getType());
        assertEquals(TokenType.GREATER_THAN_EQUALS, tokens.get(1).getType());
        assertEquals(TokenType.NUMBER, tokens.get(2).getType());
        assertEquals(TokenType.AND, tokens.get(3).getType());
        assertEquals(TokenType.IDENTIFIER, tokens.get(4).getType());
        assertEquals(TokenType.NOT_EQUALS, tokens.get(5).getType());
        assertEquals(TokenType.NUMBER, tokens.get(6).getType());
    }

    @Test
    void tokenizeWhitespace() {
        Lexer lexer = new Lexer("SELECT     *     FROM     Students     ;");
        List<Token> tokens = lexer.tokenize();

        assertEquals(TokenType.SELECT, tokens.get(0).getType());
        assertEquals(TokenType.STAR, tokens.get(1).getType());
        assertEquals(TokenType.FROM, tokens.get(2).getType());
        assertEquals(TokenType.IDENTIFIER, tokens.get(3).getType());
        assertEquals(TokenType.SEMICOLON, tokens.get(4).getType());
        assertEquals(TokenType.EOF, tokens.get(5).getType());
    }

    @Test
    void tokenizeUnterminatedString() {
        Lexer lexer = new Lexer("INSERT INTO Students VALUES ('Alice, 20);");

        assertThrows(IllegalArgumentException.class,
                () -> lexer.tokenize());
    }

    @Test
    void tokenizeUnexpectedCharacter() {
        Lexer lexer = new Lexer("SELECT & FROM Students;");

        assertThrows(IllegalArgumentException.class,
                () -> lexer.tokenize());
    }
}