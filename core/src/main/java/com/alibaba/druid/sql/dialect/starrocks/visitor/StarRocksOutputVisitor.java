package com.alibaba.druid.sql.dialect.starrocks.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLDialect;
import com.alibaba.druid.sql.ast.DistributedByType;
import com.alibaba.druid.sql.ast.SQLDataType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLHint;
import com.alibaba.druid.sql.ast.SQLPartition;
import com.alibaba.druid.sql.ast.expr.SQLArrayExpr;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.statement.SQLAlterTableAlterColumn;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLColumnConstraint;
import com.alibaba.druid.sql.ast.statement.SQLColumnDefinition;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.ast.statement.SQLExprHint;
import com.alibaba.druid.sql.ast.statement.SQLJoinTableSource;
import com.alibaba.druid.sql.ast.statement.SQLNotNullConstraint;
import com.alibaba.druid.sql.ast.statement.SQLNullConstraint;
import com.alibaba.druid.sql.ast.statement.SQLPrimaryKeyImpl;
import com.alibaba.druid.sql.dialect.starrocks.StarRocks;
import com.alibaba.druid.sql.dialect.starrocks.ast.StarRocksAggregateKey;
import com.alibaba.druid.sql.dialect.starrocks.ast.StarRocksDuplicateKey;
import com.alibaba.druid.sql.dialect.starrocks.ast.StarRocksIndexDefinition;
import com.alibaba.druid.sql.dialect.starrocks.ast.statement.StarRocksCreateResourceStatement;
import com.alibaba.druid.sql.dialect.starrocks.ast.statement.StarRocksCreateTableStatement;
import com.alibaba.druid.sql.visitor.SQLASTOutputVisitor;
import com.alibaba.druid.util.FnvHash;
import com.alibaba.druid.util.JdbcUtils;

import java.util.List;
import java.util.Locale;

/** 将 starrocks 方言语法树输出为 SQL。visit 重载按节点类型选取关键字、子句顺序和标点，调用方可以沿具体节点跟踪输出。 */
public class StarRocksOutputVisitor extends SQLASTOutputVisitor implements StarRocksASTVisitor {
    {
        this.shardingSupport = true;
    }

    /** 构造时将 starrocks 方言传给父类作为解析或输出上下文。 */
    public StarRocksOutputVisitor(StringBuilder appender) {
        super(appender, DbType.starrocks, StarRocks.DIALECT);
    }

    /** 通过父类构造入口传递 appender, dbType, dialect。 */
    public StarRocksOutputVisitor(StringBuilder appender, DbType dbType, SQLDialect dialect) {
        super(appender, dbType, dialect);
    }

    /** 构造时将 starrocks 方言传给父类作为解析或输出上下文。 */
    public StarRocksOutputVisitor(StringBuilder appender, boolean parameterized) {
        super(appender, DbType.starrocks, StarRocks.DIALECT, parameterized);
    }

    /** 通过父类构造入口传递 appender, dbType, dialect, parameterized。 */
    public StarRocksOutputVisitor(StringBuilder appender, DbType dbType, SQLDialect dialect, boolean parameterized) {
        super(appender, dbType, dialect, parameterized);
    }

    /**
     * 按 SQLExprHint 等对象类型分派，相关处理可继续读 print0。
     *
     * Print StarRocks Join Hint in bracket syntax: [BROADCAST], [SHUFFLE], [BUCKET], [COLOCATE].
     *
     * @see <a href="https://docs.starrocks.io/zh/docs/3.3/administration/Query_planning/">StarRocks Query Hint</a>
     */
    @Override
    protected void printJoinHint(SQLJoinTableSource x) {
        if (x.getHintsSize() > 0) {
            for (SQLHint hint : x.getHints()) {
                if (hint instanceof SQLExprHint) {
                    print0(" [");
                    ((SQLExprHint) hint).getExpr().accept(this);
                    print0("]");
                }
            }
        }
    }

    /** 按 StarRocksCreateTableStatement 等对象类型分派，相关处理可继续读 print0。 */
    @Override
    protected void printEngine(SQLCreateTableStatement x) {
        if (x instanceof StarRocksCreateTableStatement) {
            SQLExpr engine = ((StarRocksCreateTableStatement) x).getEngine();
            if (engine != null) {
                print0(ucase ? " ENGINE = " : " engine = ");
                engine.accept(this);
            }
        }
    }

    /** 输出 StarRocksCreateTableStatement 的 SQL 片段。 */
    public boolean visit(StarRocksCreateTableStatement x) {
        return visit((SQLCreateTableStatement) x);
    }

    /** 输出 SQLCreateTableStatement 的 SQL 片段，涉及注释。 */
    @Override
    public boolean visit(SQLCreateTableStatement x) {
        printCreateTable(x, false);
        printEngine(x);
        printUniqueKey(x);
        printComment(x.getComment());
        printPartitionBy(x);
        printDistributedBy(x);
        printOrderBy(x);
        printTableOptions(x);
        printSelectAs(x, true);
        return false;
    }

    /** 将 CREATE、TABLE、IF NOT EXISTS 等 SQL 片段写入访问器的输出。 */
    protected void printCreateTable(SQLCreateTableStatement x, boolean printSelect) {
        print0(ucase ? "CREATE " : "create ");
        printCreateTableFeatures(x);
        print0(ucase ? "TABLE " : "table ");

        if (x.isIfNotExists()) {
            print0(ucase ? "IF NOT EXISTS " : "if not exists ");
        }

        printTableSourceExpr(
                x.getTableSource()
                        .getExpr());

        printCreateTableAfterName(x);
        printTableElements(x.getTableElementList());
    }

    /** 按 StarRocksAggregateKey、StarRocksDuplicateKey 等对象类型分派，相关处理可继续读 println、print0。 */
    protected void printUniqueKey(SQLCreateTableStatement x) {
        if (x.getUnique() != null) {
            println();
            if (x.getUnique() instanceof StarRocksAggregateKey) {
                print0(ucase ? "AGGREGATE KEY (" : "aggregate key (");
            } else if (x.getUnique() instanceof StarRocksDuplicateKey) {
                print0(ucase ? "DUPLICATE KEY (" : "duplicate key (");
            } else if (x.getUnique() instanceof SQLPrimaryKeyImpl) {
                print0(ucase ? "PRIMARY KEY (" : "primary key (");
            } else {
                print0(ucase ? "UNIQUE KEY (" : "unique key (");
            }
            printAndAccept(x.getUnique().getColumns(), ", ");
            print0(")");
        }
    }

    /** 将 DISTRIBUTED BY、RANDOM BUCKETS 等 SQL 片段写入访问器的输出。 */
    protected void printDistributedBy(SQLCreateTableStatement x) {
        if (x instanceof StarRocksCreateTableStatement) {
            StarRocksCreateTableStatement createTable = (StarRocksCreateTableStatement) x;
            if (createTable.getDistributedByType() != null) {
                println();
                print0(ucase ? "DISTRIBUTED BY " : "distributed by ");
                DistributedByType distributedByType = createTable.getDistributedByType();
                if (DistributedByType.Random.equals(distributedByType)) {
                    print0(ucase ? "RANDOM BUCKETS" : "random buckets");
                    if (createTable.getBuckets() > 0) {
                        print0(" ");
                        print0(String.valueOf(createTable.getBuckets()));
                    }
                } else if (DistributedByType.Hash.equals(distributedByType) && !createTable.getDistributedBy().isEmpty()) {
                    print0(ucase ? "HASH (" : "hash (");
                    printAndAccept(createTable.getDistributedBy(), ", ");
                    print0(")");
                    if (createTable.isAutoBucket()) {
                        print0(ucase ? " BUCKETS AUTO" : " buckets auto");
                    } else if (createTable.getBuckets() > 0) {
                        print0(ucase ? " BUCKETS " : " buckets ");
                        print0(String.valueOf(createTable.getBuckets()));
                    }
                }
            }
        }
    }

    /** 根据运行时类型分别处理 StarRocksCreateTableStatement，对应分支可在此方法中定位。 */
    protected void printOrderBy(SQLCreateTableStatement x) {
        if (x instanceof StarRocksCreateTableStatement) {
            StarRocksCreateTableStatement createTable = (StarRocksCreateTableStatement) x;
            printOrderBy(createTable.getOrderBy());
        }
    }

    /** 访问过程中复用 println、print0 处理本分支的数据。 */
    @Override
    protected void printTableOptionsPrefix(SQLCreateTableStatement x) {
        println();
        print0(ucase ? "PROPERTIES (" : "properties (");
        incrementIndent();
        println();
    }

    /** 按 StarRocksCreateTableStatement 等对象类型分派，相关处理可继续读 println、print0。 */
    @Override
    protected void printTableOptions(SQLCreateTableStatement statement) {
        super.printTableOptions(statement);
        if (statement instanceof StarRocksCreateTableStatement) {
            StarRocksCreateTableStatement x = (StarRocksCreateTableStatement) statement;
            if (!x.getBrokerProperties().isEmpty()) {
                println();
                print0(ucase ? "BROKER PROPERTIES (" : "broker properties (");
                incrementIndent();
                println();
                int i = 0;
                for (SQLAssignItem property : x.getBrokerProperties()) {
                    printTableOption(property.getTarget(), property.getValue(), i);
                    ++i;
                }
                decrementIndent();
                println();
                print0(")");
            }
        }
    }

    /** 按 SQLArrayExpr、SQLIdentifierExpr 等对象类型分派，相关处理可继续读 print0、println。 */
    protected void print(List<? extends SQLExpr> exprList) {
        int size = exprList.size();
        if (size == 0) {
            return;
        }

        print0(" (");

        this.indentCount++;
        println();
        for (int i = 0; i < size; ++i) {
            SQLExpr element = exprList.get(i);

            if (element instanceof SQLArrayExpr) {
                SQLArrayExpr array = ((SQLArrayExpr) element);
                SQLExpr expr = array.getExpr();

                if (expr instanceof SQLIdentifierExpr
                        && ((SQLIdentifierExpr) expr).nameHashCode64() == FnvHash.Constants.ARRAY
                        && printNameQuote
                ) {
                    print0(((SQLIdentifierExpr) expr).getName());
                } else if (expr != null) {
                    expr.accept(this);
                }

                print('[');
                printAndAccept(array.getValues(), ", ");

                if (i != size - 1) {
                    print0(",");
                }

                print(']');
            } else {
                element.accept(this);
            }

            if (i != size - 1 && !(element instanceof SQLArrayExpr)) {
                print(',');
            }

            if (i != size - 1) {
                println();
            }
        }
        this.indentCount--;
        println();
        print(')');
    }

    /** 输出 SQLColumnDefinition 的 SQL 片段，涉及 IF NOT EXISTS 标志、名称节点、SQL 数据类型等，此分支使用 IF NOT EXISTS、AS 等关键字。 */
    public boolean visit(SQLColumnDefinition x) {
        if (x.isIfNotExists()) {
            print0(ucase ? "IF NOT EXISTS " : "if not exists ");
        }
        String columnName = replaceQuota(x.getName().getSimpleName());
        printName0(columnName);

        final SQLDataType dataType = x.getDataType();

        if (dataType != null) {
            if (JdbcUtils.isPgsqlDbType(dbType) && x.getParent() instanceof SQLAlterTableAlterColumn) {
                print0(ucase ? " TYPE " : " type ");
            } else {
                print(' ');
            }
            dataType.accept(this);
        }

        if (x.getAggType() != null) {
            visitAggType(x);
        }

        for (SQLColumnConstraint item : x.getConstraints()) {
            if (item instanceof SQLNullConstraint || item instanceof SQLNotNullConstraint) {
                print(' ');
                item.accept(this);
            }
        }

        if (x.getDefaultExpr() != null) {
            visitColumnDefault(x);
        }

        if (x.isAutoIncrement()) {
            printAutoIncrement();
        }

        if (x.getComment() != null) {
            print0(ucase ? " COMMENT " : " comment ");
            x.getComment().accept(this);
        }

        if (x.getAsExpr() != null) {
            print(' ');
            print0(ucase ? "AS " : "as ");
            x.getAsExpr().accept(this);
        }
        if (x.getBitmap() != null) {
            print(' ');
            print0(ucase ? "USING " : "using ");
            print0(ucase ? x.getBitmap().getText().toUpperCase(Locale.ROOT) : x.getBitmap().getText().toLowerCase(Locale.ROOT));
        }
        if (x.getIndexComment() != null) {
            print(' ');
            print0(ucase ? "COMMENT " : "comment ");
            x.getIndexComment().accept(this);
        }
        return false;
    }

    /** 输出 StarRocksCreateResourceStatement 的 SQL 片段，涉及 external、名称节点、properties，此分支使用 CREATE、EXTERNAL 等关键字。 */
    public boolean visit(StarRocksCreateResourceStatement x) {
        print0(ucase ? "CREATE " : "create ");
        if (x.isExternal()) {
            print0(ucase ? "EXTERNAL " : "external ");
        }

        print0(ucase ? "RESOURCE " : "resource ");
        x.getName().accept(this);
        println();

        print0(ucase ? "PROPERTIES" : "properties");
        print(x.getProperties());
        return false;
    }

    /** 输出 StarRocksIndexDefinition 的 SQL 片段，涉及索引名、列清单、索引类型等，此分支使用 INDEX 关键字。 */
    public boolean visit(StarRocksIndexDefinition x) {
        print0(ucase ? "INDEX " : "index ");
        x.getIndexName().accept(this);
        print('(');
        printAndAccept(x.getColumns(), ", ");
        print(')');
        if (x.getIndexType() != null) {
            print0(ucase ? " USING " : " using ");
            print0(x.getIndexType());
            if (!x.getIndexOption().isEmpty()) {
                print0("(");
                int i = 0;
                for (SQLAssignItem sqlAssignItem : x.getIndexOption()) {
                    printIndexOption(sqlAssignItem.getTarget(), sqlAssignItem.getValue(), i);
                    i++;
                }
                print0(")");
            }
        }
        if (x.getComment() != null) {
            print0(ucase ? " COMMENT " : " comment ");
            x.getComment().accept(this);
        }
        return false;
    }

    /** 访问过程中复用 print、print0 处理本分支的数据。 */
    protected void printIndexOption(SQLExpr name, SQLExpr value, int index) {
        if (index != 0) {
            print(", ");
        }

        String key = name.toString();

        boolean unquote = false;

        print0(key);
        if (unquote) {
            print('\'');
        }

        print0(" = ");
        value.accept(this);
    }

    /** 访问过程中复用 print0、println 处理本分支的数据。 */
    @Override
    protected void printSQLPartitions(List<SQLPartition> partitions) {
        int partitionsSize = partitions.size();
        print0(" (");
        if (partitionsSize > 0) {
            this.indentCount++;
            for (int i = 0; i < partitionsSize; ++i) {
                println();
                partitions.get(i).accept(this);
                if (i != partitionsSize - 1) {
                    print0(",");
                }
            }
            this.indentCount--;
            println();
        }
        print(')');
    }
}
