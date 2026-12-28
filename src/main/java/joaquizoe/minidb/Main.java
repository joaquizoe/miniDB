package joaquizoe.minidb;

import joaquizoe.minidb.sql.Lexer;
import joaquizoe.minidb.sql.Parser;
import joaquizoe.minidb.sql.Token;
import joaquizoe.minidb.sql.ast.CreateTableStatement;
import joaquizoe.minidb.sql.ast.SelectStatement;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        String sql = """
                CREATE TABLE Students (
                    id INT,
                    name VARCHAR(100),
                    age INT
                );
                """;

        Lexer lexer = new Lexer(sql);

        Parser parser = new Parser(lexer.tokenize());

        CreateTableStatement statement = parser.parseCreateTable();

        System.out.println(statement);
        System.out.println("Table: " + statement.getTableName());

        for(var column : statement.getColumns()) {
            System.out.println(column);
        }
    }
}
