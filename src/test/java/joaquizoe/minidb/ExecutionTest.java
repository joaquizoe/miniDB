package joaquizoe.minidb;

import joaquizoe.minidb.storage.DiskManager;
import joaquizoe.minidb.table.Record;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ExecutionTest {

    private DiskManager diskManager;
    private  Database database;
    private Execution execution;

    @BeforeEach
    void setUp() throws IOException {
        diskManager = new DiskManager("test.db");
        database = new Database(diskManager);
        execution = new Execution(database);
    }

    @AfterEach
    void tearDown() throws IOException {
        diskManager.close();
        Files.deleteIfExists(Path.of("test.db"));
        Files.deleteIfExists(Path.of("catalog.dat"));
    }

    @Test
    void executeCreateTable() throws IOException {
        execution.executeSQL(
                "CREATE TABLE Students (name VARCHAR(50), age INT);");

        assertNotNull(database.getTable("Students"));
    }

    @Test
    void executeInsert() throws IOException {
        execution.executeSQL(
                "CREATE TABLE Students (name VARCHAR(50), age INT);");

        execution.executeSQL(
                "INSERT INTO Students VALUES ('Alice', 18);"
        );

        List<Record> records = (List<Record>)
                execution.executeSQL("SELECT * FROM Students;");

        assertEquals(1, records.size());
        assertEquals("Alice", records.get(0).getValue("name"));
    }

    @Test
    void executeSelect() throws IOException {
        execution.executeSQL(
                "CREATE TABLE Students (name VARCHAR(50), age INT);");

        execution.executeSQL(
                "INSERT INTO Students VALUES ('Alice', 18);"
        );

        execution.executeSQL(
                "INSERT INTO Students VALUES ('John', 20);"
        );

        execution.executeSQL(
                "INSERT INTO Students VALUES ('Mark', 22);"
        );

        List<Record> records = (List<Record>)
                execution.executeSQL("SELECT name FROM Students WHERE age > 20;");

        assertEquals(1, records.size());
        assertEquals("Mark", records.get(0).getValue("name"));
    }

    @Test
    void executeUpdate() throws IOException {
        execution.executeSQL(
                "CREATE TABLE Students (name VARCHAR(50), age INT);");

        execution.executeSQL(
                "INSERT INTO Students VALUES ('Alice', 18);"
        );

        execution.executeSQL("UPDATE Students SET name = 'Stacy' WHERE age = 18;");

        List<Record> records = (List<Record>)
                execution.executeSQL("SELECT * FROM Students;");

        assertEquals("Stacy", records.get(0).getValue("name"));
    }

    @Test
    void executeDeleteFirstRecord() throws IOException {
        execution.executeSQL(
                "CREATE TABLE Students (name VARCHAR(50), age INT);");

        execution.executeSQL(
                "INSERT INTO Students VALUES ('Alice', 18);"
        );

        execution.executeSQL(
                "INSERT INTO Students VALUES ('John', 20);"
        );

        execution.executeSQL(
                "INSERT INTO Students VALUES ('Mark', 22);"
        );

        execution.executeSQL("DELETE FROM Students WHERE name = 'Alice';");

        List<Record> records = (List<Record>)
                execution.executeSQL("SELECT * FROM Students;");

        assertEquals(2, records.size());
        assertEquals("John", records.get(0).getValue("name"));
    }

    @Test
    void executeDeleteMiddleRecord() throws IOException {
        execution.executeSQL(
                "CREATE TABLE Students (name VARCHAR(50), age INT);");

        execution.executeSQL(
                "INSERT INTO Students VALUES ('Alice', 18);"
        );

        execution.executeSQL(
                "INSERT INTO Students VALUES ('John', 20);"
        );

        execution.executeSQL(
                "INSERT INTO Students VALUES ('Mark', 22);"
        );

        execution.executeSQL("DELETE FROM Students WHERE name = 'John';");

        List<Record> records = (List<Record>)
                execution.executeSQL("SELECT * FROM Students;");

        assertEquals(2, records.size());
        assertNotEquals("John", records.get(1).getValue("name"));
    }

    @Test
    void executeDropTable() throws IOException {
        execution.executeSQL(
                "CREATE TABLE Students (name VARCHAR(50), age INT);");

        execution.executeSQL(
                "INSERT INTO Students VALUES ('Alice', 18);"
        );

        execution.executeSQL("DROP TABLE Students;");

        assertThrows(IllegalArgumentException.class,
                () -> database.getTable("Students"));
    }
}