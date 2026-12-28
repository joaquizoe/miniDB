package joaquizoe.minidb.sql.ast;

public class ColumnDefinition {

    private final String name;
    private final String dataType;
    private final Integer length;

    public ColumnDefinition(String name, String dataType, Integer length) {
        this.name = name;
        this.dataType = dataType;
        this.length = length;
    }

    public String getName() {
        return name;
    }

    public String getDataType() {
        return dataType;
    }

    public Integer getLength() {
        return length;
    }

    @Override
    public String toString() {
        if(length == null) {
            return name + " " + dataType;
        }

        return name + " " + dataType + "(" + length + ")";
    }
}
