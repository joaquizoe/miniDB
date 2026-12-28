package joaquizoe.minidb.sql.ast;

public class Condition {

    private final String column;
    private final String operator;
    private final String value;
    private final String logicalOperator;

    public Condition(String column, String operator, String value, String logicalOperator) {
        this.column = column;
        this.operator = operator;
        this.value = value;
        this.logicalOperator = logicalOperator;
    }

    public String getColumn() {
        return column;
    }

    public String getOperator() {
        return operator;
    }

    public String getValue() {
        return value;
    }

    public String getLogicalOperator() {
        return logicalOperator;
    }

    @Override
    public String toString() {
        String condition =  column + " " + operator + " " + value;

        if(logicalOperator == null) {
            return condition;
        }

        return logicalOperator + " " + condition;
    }
}
