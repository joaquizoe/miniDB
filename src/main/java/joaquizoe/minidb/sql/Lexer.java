package joaquizoe.minidb.sql;

import java.util.ArrayList;
import java.util.List;

public class Lexer {

    private final String input;
    private int position;

    public Lexer(String input) {
        this.input = input;
        this.position = 0;
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();

        while(position < input.length()) {
            char current = input.charAt(position);

            if(Character.isWhitespace(current)) {
                position++;
                continue;
            }

            switch(current) {
                case '*' -> {
                    tokens.add(new Token(TokenType.STAR, "*"));
                    position++;
                }

                case ',' -> {
                    tokens.add(new Token(TokenType.COMMA, ","));
                    position++;
                }

                case ';' -> {
                    tokens.add(new Token(TokenType.SEMICOLON, ";"));
                    position++;
                }

                case '(' -> {
                    tokens.add(new Token(TokenType.LEFT_PARENTHESES, "("));
                    position++;
                }

                case ')' -> {
                    tokens.add(new Token(TokenType.RIGHT_PARENTHESES, ")"));
                    position++;
                }

                case '=' -> {
                    tokens.add(new Token(TokenType.EQUALS, "="));
                    position++;
                }

                case '>' -> {
                    if(position + 1 < input.length() &&
                    input.charAt(position + 1) == '=') {
                        tokens.add(new Token(TokenType.GREATER_THAN_EQUALS, ">="));
                        position += 2;
                    } else {
                        tokens.add(new Token(TokenType.GREATER_THAN, ">"));
                        position++;
                    }
                }

                case '<' -> {
                    if(position + 1 < input.length() &&
                    input.charAt(position + 1) == '=') {
                        tokens.add(new Token(TokenType.LESS_THAN_EQUALS, "<="));
                        position += 2;
                    } else {
                        tokens.add(new Token(TokenType.LESS_THAN, "<"));
                        position++;
                    }
                }

                case '!' -> {
                    if(position + 1 < input.length() &&
                    input.charAt(position + 1) == '=') {
                        tokens.add(new Token(TokenType.NOT_EQUALS, "!="));
                        position += 2;
                    } else {
                        throw new IllegalArgumentException("Unexpected character: " + current);
                    }
                }

                case '\'' -> readString(tokens);

                default -> {
                    if(Character.isLetter(current) || current == '_') {
                        readIdentifier(tokens);
                    } else if(Character.isDigit(current)) {
                        readNumber(tokens);
                    } else {
                        throw new IllegalArgumentException(
                                "Unexpected character: " + current
                        );
                    }
                }
            }
        }

        tokens.add(new Token(TokenType.EOF, ""));
        return tokens;
    }

    private void readString(List<Token> tokens) {
        position++;

        int start = position;

        while(position < input.length() && input.charAt(position) != '\'') {
            position++;
        }

        if(position >= input.length()) {
            throw new IllegalArgumentException("Unterminated string");
        }

        String value = input.substring(start, position);
        position++;
        tokens.add(new Token(TokenType.STRING, value));
    }

    private void readIdentifier(List<Token> tokens) {
        int start = position;

        while(position < input.length() &&
                (Character.isLetterOrDigit(input.charAt(position)) ||
                        input.charAt(position) == '_')) {
            position++;
        }

        String value = input.substring(start, position);
        TokenType token = getKeyword(value);

        tokens.add(new Token(token, value));
    }

    private TokenType getKeyword(String value) {
        return switch(value.toUpperCase()) {
            case "SELECT" -> TokenType.SELECT;
            case "FROM" -> TokenType.FROM;
            case "WHERE" -> TokenType.WHERE;
            case "AND" -> TokenType.AND;
            case "OR" -> TokenType.OR;
            case "INSERT" -> TokenType.INSERT;
            case "INTO" -> TokenType.INTO;
            case "VALUES" -> TokenType.VALUES;
            case "CREATE" -> TokenType.CREATE;
            case "TABLE" -> TokenType.TABLE;
            case "DELETE" -> TokenType.DELETE;
            case "UPDATE" -> TokenType.UPDATE;
            case "SET" -> TokenType.SET;
            case "DROP" -> TokenType.DROP;
            case "INT" -> TokenType.INT;
            case "VARCHAR" -> TokenType.VARCHAR;
            default -> TokenType.IDENTIFIER;
        };
    }

    private void readNumber(List<Token> tokens) {
        int start = position;

        while(position < input.length() &&
                Character.isDigit(input.charAt(position))) {
            position++;
        }

        String value = input.substring(start, position);
        tokens.add(new Token(TokenType.NUMBER, value));
    }
}