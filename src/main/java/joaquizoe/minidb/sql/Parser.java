package joaquizoe.minidb.sql;

import joaquizoe.minidb.sql.ast.ColumnDefinition;
import joaquizoe.minidb.sql.ast.Condition;
import joaquizoe.minidb.sql.ast.CreateTableStatement;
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

    public CreateTableStatement parseCreateTable() {
        // CREATE TABLE students (column1 int, column2 varchar(10));
        expect(TokenType.CREATE);
        expect(TokenType.TABLE);

        Token tableName = expect(TokenType.IDENTIFIER);

        List<ColumnDefinition> columns = new ArrayList<>();

        expect(TokenType.LEFT_PARENTHESES);

        while(true) {
            Token columnName = expect(TokenType.IDENTIFIER);

            Token dataType = advance();

            if(dataType.getType() != TokenType.INT &&
            dataType.getType() != TokenType.VARCHAR) {
                throw new IllegalArgumentException("Invalid data type");
            }

            Integer length = null;

            if(dataType.getType() == TokenType.VARCHAR) {
                expect(TokenType.LEFT_PARENTHESES);

                Token lengthToken = expect(TokenType.NUMBER);
                length = Integer.parseInt(lengthToken.getValue());

                if(length <= 0) {
                    throw new IllegalArgumentException("Invalid VARCHAR size");
                }

                expect(TokenType.RIGHT_PARENTHESES);
            }

            columns.add(new ColumnDefinition(columnName.getValue(),
                    dataType.getValue(), length));

            if(peek().getType() == TokenType.COMMA) {
                advance();
            } else {
                break;
            }
        }

        expect(TokenType.RIGHT_PARENTHESES);
        expect(TokenType.SEMICOLON);
        expect(TokenType.EOF);

        return new CreateTableStatement(tableName.getValue(), columns);
    }
}
