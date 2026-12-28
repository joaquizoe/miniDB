package joaquizoe.minidb;

import joaquizoe.minidb.sql.Lexer;
import joaquizoe.minidb.sql.Parser;
import joaquizoe.minidb.sql.Token;
import joaquizoe.minidb.sql.ast.SelectStatement;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        String[] queries = {
                "SELECT * FROM Students WHERE age = 20;",
                "SELECT * FROM Students WHERE age > 18;",
                "SELECT * FROM Students WHERE age < 25;",
                "SELECT * FROM Students WHERE age != 20;",
                "SELECT * FROM Students WHERE age >= 18;",
                "SELECT * FROM Students WHERE age <= 25;",
                "SELECT * FROM Students WHERE age > 18 AND age < 25;",
                "SELECT * FROM Students WHERE age > 18 OR age < 25;",
                "SELECT * FROM Students WHERE age >= 18 AND name = 'Alice';"
        };

        for(int i = 0; i < queries.length; i++) {
            Lexer lexer = new Lexer(queries[i]);

            List<Token> tokens = lexer.tokenize();

            Parser parser = new Parser(tokens);

            SelectStatement statement = parser.parseSelect();

            System.out.println(statement.getColumns());
            System.out.println(statement.getTable());
            System.out.println(statement.getConditions());
        }
    }
}
