package com.alibaba.druid.sql.dialect.clickhouse.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.clickhouse.CK;
import com.alibaba.druid.sql.dialect.clickhouse.ast.CKAlterTableUpdateStatement;
import com.alibaba.druid.sql.dialect.clickhouse.ast.CKCreateMaterializedViewStatement;
import com.alibaba.druid.sql.dialect.clickhouse.ast.CKCreateTableStatement;
import com.alibaba.druid.sql.dialect.clickhouse.ast.CKDropTableStatement;
import com.alibaba.druid.sql.dialect.clickhouse.ast.CKSelectQueryBlock;
import com.alibaba.druid.sql.dialect.clickhouse.ast.ClickhouseColumnCodec;
import com.alibaba.druid.sql.dialect.clickhouse.ast.ClickhouseColumnTTL;
import com.alibaba.druid.sql.parser.CharTypes;
import com.alibaba.druid.sql.visitor.SQLASTOutputVisitor;
import com.alibaba.druid.sql.visitor.VisitorFeature;
import com.alibaba.druid.util.StringUtils;

import java.util.List;

/** 将 clickhouse 方言语法树输出为 SQL。visit 重载按节点类型选取关键字、子句顺序和标点，调用方可以沿具体节点跟踪输出。 */
public class CKOutputVisitor extends SQLASTOutputVisitor implements CKASTVisitor {
    /** 构造时将 clickhouse 方言传给父类作为解析或输出上下文。 */
    public CKOutputVisitor(StringBuilder appender) {
        super(appender, DbType.clickhouse, CK.DIALECT);
    }

    /** 通过父类构造入口传递 appender, dbType。 */
    public CKOutputVisitor(StringBuilder appender, DbType dbType) {
        super(appender, dbType);
    }

    /** 构造时将 clickhouse 方言传给父类作为解析或输出上下文。 */
    public CKOutputVisitor(StringBuilder appender, boolean parameterized) {
        super(appender, DbType.clickhouse, CK.DIALECT, parameterized);
    }

    /** 输出 SQLWithSubqueryClause.Entry 的 SQL 片段，涉及 prefixAlias、别名，此分支使用 AS 关键字。 */
    @Override
    public boolean visit(SQLWithSubqueryClause.Entry x) {
        if (x.isPrefixAlias()) {
            print0(x.getAlias());
            print(' ');
            print0(ucase ? "AS " : "as ");
            printWithExpr(x);
        } else {
            printWithExpr(x);
            print(' ');
            print0(ucase ? "AS " : "as ");
            print0(x.getAlias());
        }

        return false;
    }

    /** 访问过程中复用 print、println 处理本分支的数据。 */
    private void printWithExpr(SQLWithSubqueryClause.Entry x) {
        if (x.getExpr() != null) {
            x.getExpr().accept(this);
        } else if (x.getSubQuery() != null) {
            print('(');
            println();
            SQLSelect query = x.getSubQuery();
            if (query != null) {
                query.accept(this);
            } else {
                x.getReturningStatement().accept(this);
            }
            println();
            print(')');
        }
    }

    /** 输出 SQLStructDataType 的 SQL 片段，涉及字段清单。 */
    public boolean visit(SQLStructDataType x) {
        print0(ucase ? "NESTED (" : "nested (");
        incrementIndent();
        println();
        printlnAndAccept(x.getFields(), ",");
        decrementIndent();
        println();
        print(')');
        return false;
    }

    /** 输出 SQLStructDataType.Field 的 SQL 片段，涉及名称节点、SQL 数据类型。 */
    @Override
    public boolean visit(SQLStructDataType.Field x) {
        SQLName name = x.getName();
        if (name != null) {
            name.accept(this);
        }
        SQLDataType dataType = x.getDataType();

        if (dataType != null) {
            print(' ');
            dataType.accept(this);
        }

        return false;
    }

    /** 输出 SQLPartitionByList 的 SQL 片段，涉及列清单、分区清单。 */
    @Override
    public boolean visit(SQLPartitionByList x) {
        if (x.getColumns().size() == 1) {
            x.getColumns().get(0).accept(this);
        } else {
            print('(');
            printAndAccept(x.getColumns(), ", ");
            print0(")");
        }

        printPartitionsCountAndSubPartitions(x);

        printSQLPartitions(x.getPartitions());
        return false;
    }

    /** 将 CREATE、TABLE、IF NOT EXISTS 等 SQL 片段写入访问器的输出。 */
    @Override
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
        printPartitionedBy(x);
        printClusteredBy(x);
        printCreateTableLike(x);

        printSelectAs(x, printSelect);
    }
    /** 输出 CKCreateTableStatement 的 SQL 片段，涉及分区方式、ORDER BY 排序子句、primaryKey 等，此分支使用 PARTITION BY、SAMPLE BY 等关键字。 */
    @Override
    public boolean visit(CKCreateTableStatement x) {
        super.visit((SQLCreateTableStatement) x);

//        SQLPartitionBy partitionBy = x.getPartitioning();
//        if (partitionBy != null) {
//            println();
//            print0(ucase ? "PARTITION BY " : "partition by ");
//            partitionBy.accept(this);
//        }

        SQLOrderBy orderBy = x.getOrderBy();
        if (orderBy != null) {
            println();
            orderBy.accept(this);
        }

        SQLPrimaryKey primaryKey = x.getPrimaryKey();
        if (primaryKey != null) {
            println();
            primaryKey.accept(this);
        }

        SQLExpr sampleBy = x.getSampleBy();
        if (sampleBy != null) {
            println();
            print0(ucase ? "SAMPLE BY " : "sample by ");
            sampleBy.accept(this);
        }

        SQLExpr ttl = x.getTtl();
        if (ttl != null) {
            println();
            print0(ucase ? "TTL " : "ttl ");
            ttl.accept(this);
        }

        List<SQLAssignItem> settings = x.getSettings();
        if (!settings.isEmpty()) {
            println();
            print0(ucase ? "SETTINGS " : "settings ");
            printAndAccept(settings, ", ");
        }
        printComment(x.getComment());
        return false;
    }

    /** 输出 SQLAlterTableAddColumn 的 SQL 片段，涉及列清单，此分支使用 ADD COLUMN 关键字。 */
    public boolean visit(SQLAlterTableAddColumn x) {
        print0(ucase ? "ADD COLUMN " : "add column ");
        printAndAccept(x.getColumns(), ", ");
        return false;
    }

    /** 输出 CKAlterTableUpdateStatement 的 SQL 片段，涉及表名、clusterName、子项列表等，此分支使用 ALTER TABLE 关键字。 */
    @Override
    public boolean visit(CKAlterTableUpdateStatement x) {
        print0(ucase ? "ALTER TABLE " : "alter table ");
        printExpr(x.getTableName());
        if (x.getClusterName() != null) {
            print0(ucase ? " ON CLUSTER " : " on cluster ");
            if (parameterized) {
                print('?');
            } else {
                printExpr(x.getClusterName());
            }
        }
        print0(ucase ? " UPDATE " : " update ");
        for (int i = 0, size = x.getItems().size(); i < size; ++i) {
            if (i != 0) {
                print0(", ");
            }
            SQLUpdateSetItem item = x.getItems().get(i);
            visit(item);
        }
        if (x.getPartitionId() != null) {
            print0(ucase ? " IN PARTITION " : " in partition ");
            if (parameterized) {
                print('?');
            } else {
                printExpr(x.getPartitionId());
            }
        }
        if (x.getWhere() != null) {
            print0(ucase ? " WHERE " : " where ");
            x.getWhere().accept(this);
        }

        return false;
    }

    /** 输出 ClickhouseColumnCodec 的 SQL 片段，涉及表达式。 */
    @Override
    public boolean visit(ClickhouseColumnCodec x) {
        print0(ucase ? "CODEC(" : "codec(");
        printExpr(x.getExpr());
        print(")");
        return false;
    }

    /** 输出 ClickhouseColumnTTL 的 SQL 片段，涉及表达式。 */
    public boolean visit(ClickhouseColumnTTL x) {
        print0(ucase ? " TTL " : " ttl ");
        printExpr(x.getExpr());
        return false;
    }

    /** 访问过程中复用 isEnabled、print0 处理本分支的数据。 */
    @Override
    public void printComment(String comment) {
        if (comment == null) {
            return;
        }

        if (isEnabled(VisitorFeature.OutputSkipMultilineComment) && comment.startsWith("/*")) {
            return;
        }

        if (isEnabled(VisitorFeature.OutputSkipSingleLineComment)
                && (comment.startsWith("-") || comment.startsWith("#"))) {
            return;
        }

        if (comment.startsWith("--")
                && comment.length() > 2
                && comment.charAt(2) != ' '
                && comment.charAt(2) != '-') {
            print0("-- ");
            print0(comment.substring(2));
        } else if (comment.startsWith("#")
                && comment.length() > 1
                && comment.charAt(1) != ' '
                && comment.charAt(1) != '#') {
            print0("# ");
            print0(comment.substring(1));
        } else if (comment.startsWith("/*")) {
            println();
            print0(comment);
        } else if (comment.startsWith("--")) {
            print0(comment);
        }

        char first = '\0';
        for (int i = 0; i < comment.length(); i++) {
            char c = comment.charAt(i);
            if (CharTypes.isWhitespace(c)) {
                continue;
            }
            first = c;
            break;
        }

        if (first == '-' || first == '#') {
            endLineComment = true;
        }
    }

    /** 将 SETTINGS、FORMAT 等 SQL 片段写入访问器的输出。 */
    @Override
    protected void printAfterFetch(SQLSelectQueryBlock queryBlock) {
        if (queryBlock instanceof CKSelectQueryBlock) {
            CKSelectQueryBlock ckSelectQueryBlock = ((CKSelectQueryBlock) queryBlock);
            if (!ckSelectQueryBlock.getSettings().isEmpty()) {
                println();
                print0(ucase ? "SETTINGS " : "settings ");
                printAndAccept(ckSelectQueryBlock.getSettings(), ", ");
            }
            if (ckSelectQueryBlock.getFormat() != null) {
                println();
                print0(ucase ? "FORMAT " : "format ");
                ckSelectQueryBlock.getFormat().accept(this);
            }
        }
    }

    /** 将 PREWHERE、WHERE 等 SQL 片段写入访问器的输出。 */
    protected void printWhere(SQLSelectQueryBlock queryBlock) {
        if (queryBlock instanceof CKSelectQueryBlock) {
            SQLExpr preWhere = ((CKSelectQueryBlock) queryBlock).getPreWhere();
            if (preWhere != null) {
                println();
                print0(ucase ? "PREWHERE " : "prewhere ");
                printExpr(preWhere);
            }
        }

        SQLExpr where = queryBlock.getWhere();
        if (where == null) {
            return;
        }

        println();
        print0(ucase ? "WHERE " : "where ");

        List<String> beforeComments = where.getBeforeCommentsDirect();
        if (beforeComments != null && !beforeComments.isEmpty() && isPrettyFormat()) {
            printlnComments(beforeComments);
        }
        printExpr(where, parameterized);
    }

    /** 按 CKSelectQueryBlock 等对象类型分派，相关处理可继续读 println、print0。 */
    @Override
    protected void printFrom(SQLSelectQueryBlock x) {
        SQLTableSource from = x.getFrom();
        if (from == null) {
            return;
        }

        List<String> beforeComments = from.getBeforeCommentsDirect();
        if (beforeComments != null) {
            for (String comment : beforeComments) {
                println();
                print0(comment);
            }
        }

        super.printFrom(x);
        if (x instanceof CKSelectQueryBlock && ((CKSelectQueryBlock) x).isFinal()) {
            print0(ucase ? " FINAL" : " final");
        }
    }

    /** 按 CKSelectQueryBlock 等对象类型分派，相关处理可继续读 print0。 */
    @Override
    protected void printGroupBy(SQLSelectQueryBlock x) {
        super.printGroupBy(x);
        if (x instanceof CKSelectQueryBlock && ((CKSelectQueryBlock) x).isWithTotals()) {
            print0(ucase ? " WITH TOTALS" : " with totals");
        }
    }

    /** 按 CKSelectQueryBlock 等对象类型分派，相关处理可继续读 print0。 */
    @Override
    protected void printOrderBy(SQLSelectQueryBlock x) {
        super.printOrderBy(x);
        if (x instanceof CKSelectQueryBlock && ((CKSelectQueryBlock) x).isWithFill()) {
            print0(ucase ? " WITH FILL" : " with fill");
        }
    }

    /** 按 CKSelectQueryBlock 等对象类型分派，相关处理可继续读 print0。 */
    @Override
    protected void printLimit(SQLSelectQueryBlock x) {
        super.printLimit(x);
        if (x instanceof CKSelectQueryBlock && ((CKSelectQueryBlock) x).isWithTies()) {
            print0(ucase ? " WITH TIES" : " with ties");
        }
    }

    /** 按 CKCreateTableStatement 等对象类型分派，相关处理可继续读 print0、print。 */
    @Override
    protected void printCreateTableAfterName(SQLCreateTableStatement x) {
        if (x instanceof CKCreateTableStatement) {
            CKCreateTableStatement ckStmt = (CKCreateTableStatement) x;
            if (!StringUtils.isEmpty(ckStmt.getOnClusterName())) {
                print0(ucase ? " ON CLUSTER " : " on cluster ");
                print(ckStmt.getOnClusterName());
            }
        }
    }

    /** 按 CKCreateTableStatement 等对象类型分派，相关处理可继续读 print0。 */
    @Override
    protected void printEngine(SQLCreateTableStatement x) {
        if (x instanceof CKCreateTableStatement) {
            SQLExpr engine = ((CKCreateTableStatement) x).getEngine();
            if (engine != null) {
                print0(ucase ? " ENGINE = " : " engine = ");
                engine.accept(this);
            }
        }
    }

    /** 输出 SQLMapDataType 的 SQL 片段，涉及 keyType、valueType。 */
    @Override
    public boolean visit(SQLMapDataType x) {
        print0(ucase ? "MAP(" : "map(");

        SQLDataType keyType = x.getKeyType();
        SQLDataType valueType = x.getValueType();

        keyType.accept(this);
        print0(", ");

        valueType.accept(this);
        print(')');
        return false;
    }

    /** 输出 SQLArrayDataType 的 SQL 片段，涉及 componentType。 */
    @Override
    public boolean visit(SQLArrayDataType x) {
        print0(ucase ? "ARRAY(" : "array(");
        x.getComponentType().accept(this);
        print(')');
        return false;
    }

    /**
     * 输出 CKCreateMaterializedViewStatement 的 SQL 片段，涉及 IF NOT EXISTS 标志、名称节点、onCluster 等，此分支使用 CREATE MATERIALIZED VIEW、IF NOT EXISTS 等关键字。
     */
    @Override
    public boolean visit(CKCreateMaterializedViewStatement x) {
        print0(ucase ? "CREATE MATERIALIZED VIEW " : "create materialized view ");

        if (x.isIfNotExists()) {
            print0(ucase ? "IF NOT EXISTS " : "if not exists ");
        }

        x.getName().accept(this);

        if (x.getOnCluster() != null) {
            print0(ucase ? " ON CLUSTER " : " on cluster ");
            print0(x.getOnCluster());
        }

        SQLName to = x.getTo();
        if (to != null) {
            print0(ucase ? " TO " : " to ");
            to.accept(this);
        }

        if (x.getEngine() != null) {
            println();
            print0(ucase ? "ENGINE = " : "engine = ");
            x.getEngine().accept(this);
        }

        if (x.getCkPartitionBy() != null) {
            println();
            print0(ucase ? "PARTITION BY " : "partition by ");
            x.getCkPartitionBy().accept(this);
        }

        if (x.getPrimaryKey() != null) {
            println();
            print0(ucase ? "PRIMARY KEY " : "primary key ");
            x.getPrimaryKey().accept(this);
        }

        if (x.getOrderBy() != null) {
            println();
            x.getOrderBy().accept(this);
        }

        if (!x.getSettings().isEmpty()) {
            println();
            print0(ucase ? "SETTINGS " : "settings ");
            printAndAccept(x.getSettings(), ", ");
        }

        if (x.isPopulate()) {
            println();
            print0(ucase ? "POPULATE" : "populate");
        }

        SQLSelect query = x.getQuery();
        if (query != null) {
            println();
            print0(ucase ? "AS" : "as");
            println();
            query.accept(this);
        }

        return false;
    }

    /** 输出 CKDropTableStatement 的 SQL 片段，涉及 IF EXISTS 标志、tableSources、onClusterName，此分支使用 DROP TABLE、IF EXISTS 关键字。 */
    @Override
    public boolean visit(CKDropTableStatement x) {
        print0(ucase ? "DROP TABLE " : "drop table ");

        if (x.isIfExists()) {
            print0(ucase ? "IF EXISTS " : "if exists ");
        }

        printAndAccept(x.getTableSources(), ", ");

        // 输出 ON CLUSTER
        if (x.getOnClusterName() != null && !x.getOnClusterName().isEmpty()) {
            print0(ucase ? " ON CLUSTER " : " on cluster ");
            print0(x.getOnClusterName());
        }

        return false;
    }
}
