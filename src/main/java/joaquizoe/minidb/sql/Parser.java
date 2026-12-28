package joaquizoe.minidb.sql;

import joaquizoe.minidb.sql.ast.Condition;
import joaquizoe.minidb.sql.ast.SelectStatement;

import java.util.ArrayList;
import java.util.List;

public class Parser {

    private final List<Token> tokens;
    private int position;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
        this.position = 0;
    }

    private Token peek() {
        return tokens.get(position);
    }

    private Token advance() {
        if(position < tokens.size()) {
            position++;
        }

        return tokens.get(position - 1);
    }

    private Token expect(TokenType type) {
        Token token = peek();

        if(token.getType() != type) {
            throw new IllegalArgumentException(
                    "Expected: " + type + " Actual: " + token.getType()
            );
        }

        return advance();
    }

    public SelectStatement parseSelect() {
        expect(TokenType.SELECT);

        List<String> columns = new ArrayList<>();

        if(peek().getType() == TokenType.STAR) {
            advance();
            columns.add("*");
        } else {
            columns.add(expect(TokenType.IDENTIFIER).getValue());

            while(peek().getType() == TokenType.COMMA) {
                advance();
                columns.add(expect(TokenType.IDENTIFIER).getValue());
            }
        }

        expect(TokenType.FROM);

        Token table = expect(TokenType.IDENTIFIER);

        List<Condition> conditions = new ArrayList<>();

        if(peek().getType() == TokenType.WHERE) {
            advance();
            String logicalOperator = null;

            while(true) {
                Token column = expect(TokenType.IDENTIFIER);
                Token operator = advance();

                if(operator.getType() != TokenType.EQUALS &&
                        operator.getType() != TokenType.GREATER_THAN &&
                        operator.getType() != TokenType.LESS_THAN &&
                        operator.getType() != TokenType.NOT_EQUALS &&
                        operator.getType() != TokenType.GREATER_THAN_EQUALS &&
                        operator.getType() != TokenType.LESS_THAN_EQUALS) {
                    throw new IllegalArgumentException("Invalid comaprison operator");
                }

                Token value;

                if(peek().getType() == TokenType.STRING) {
                    value = advance();
                } else {
                    value = expect(TokenType.NUMBER);
                }

                conditions.add(new Condition( column.getValue(),
                        operator.getValue(),
                        value.getValue(),
                        logicalOperator
                ));

                if(peek().getType() == TokenType.AND ||
                peek().getType() == TokenType.OR) {
                    logicalOperator = advance().getValue();
                } else {
                    break;
                }
            }
        }

        expect(TokenType.SEMICOLON);
        expect(TokenType.EOF);

        return new SelectStatement(columns, table.getValue(), conditions);
    }
}
