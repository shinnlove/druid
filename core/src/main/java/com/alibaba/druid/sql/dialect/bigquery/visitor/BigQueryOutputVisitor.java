package com.alibaba.druid.sql.dialect.bigquery.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.expr.*;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.bigquery.BQ;
import com.alibaba.druid.sql.dialect.bigquery.ast.*;
import com.alibaba.druid.sql.visitor.SQLASTOutputVisitor;
import com.alibaba.druid.util.FnvHash;

import java.util.List;

/** 将 bigquery 方言语法树输出为 SQL。visit 重载按节点类型选取关键字、子句顺序和标点，调用方可以沿具体节点跟踪输出。 */
public class BigQueryOutputVisitor extends SQLASTOutputVisitor
        implements BigQueryVisitor {
    /** 构造时将 bigquery 方言传给父类作为解析或输出上下文。 */
    public BigQueryOutputVisitor(StringBuilder appender) {
        super(appender, DbType.bigquery, BQ.DIALECT);
    }

    /** 构造时将 bigquery 方言传给父类作为解析或输出上下文。 */
    public BigQueryOutputVisitor(StringBuilder appender, boolean parameterized) {
        super(appender, DbType.bigquery, BQ.DIALECT, parameterized);
    }

    /** 将 PARTITION BY 等 SQL 片段写入访问器的输出。 */
    protected void printPartitionedBy(SQLCreateTableStatement x) {
        List<SQLExpr> partitionBy;
        if (!(x instanceof BigQueryCreateTableStatement)) {
            return;
        } else {
            partitionBy = ((BigQueryCreateTableStatement) x).getPartitionBy();
        }
        if (partitionBy.isEmpty()) {
            return;
        }
        println();
        print0(ucase ? "PARTITION BY " : "partition by ");
        printAndAccept(((BigQueryCreateTableStatement) x).getPartitionBy(), ",");
    }

    /** 访问过程中复用 print0、print 处理本分支的数据。 */
    protected void printPartitionedByColumn(SQLColumnDefinition column) {
        String function = (String) column.getName().getAttribute("function");
        if (function != null) {
            print0(function);
            print('(');
        }
        column.accept(this);
        if (function != null) {
            print(')');
        }
    }

    /** 将 CLONE 等 SQL 片段写入访问器的输出。 */
    protected void printCreateTableLike(SQLCreateTableStatement x) {
        SQLExprTableSource like = x.getLike();
        if (like == null) {
            return;
        }
        println();
        print0(ucase ? "CLONE " : "clone ");
        like.accept(this);
    }

    /** 输出 BigQuerySelectQueryBlock 的 SQL 片段。 */
    public boolean visit(BigQuerySelectQueryBlock x) {
        return visit((SQLSelectQueryBlock) x);
    }

    /** 根据运行时类型分别处理 BigQuerySelectQueryBlock，对应分支可在此方法中定位。 */
    protected void printSelectListBefore(SQLSelectQueryBlock x) {
        if (x instanceof BigQuerySelectQueryBlock) {
            printSelectListBefore((BigQuerySelectQueryBlock) x);
            return;
        }

        super.printSelectListBefore(x);
    }

    /** 访问过程中复用 print0、incrementIndent 处理本分支的数据。 */
    protected void printSelectListBefore(BigQuerySelectQueryBlock x) {
        if (x.isAsStruct()) {
            print0(ucase ? " AS STRUCT" : " as struct");
        }

        BigQuerySelectQueryBlock.DifferentialPrivacy privacy = x.getDifferentialPrivacy();
        if (privacy != null) {
            incrementIndent();
            println();
            privacy.accept(this);
            decrementIndent();
        } else {
            print(' ');
        }
    }

    /** 输出 BigQuerySelectQueryBlock.DifferentialPrivacy 的 SQL 片段，涉及选项集合，此分支使用 WITH DIFFERENTIAL_PRIVACY 关键字。 */
    public boolean visit(BigQuerySelectQueryBlock.DifferentialPrivacy x) {
        print0(ucase ? "WITH DIFFERENTIAL_PRIVACY" : "with differential_privacy");
        println();
        print0(ucase ? "OPTIONS (" : "options (");
        printAndAccept(x.getOptions(), ",");
        print(')');
        println();
        return false;
    }

    /** 访问过程中复用 print0、printAndAccept 处理本分支的数据。 */
    protected void printColumnProperties(SQLColumnDefinition x) {
        List<SQLAssignItem> colProperties = x.getColPropertiesDirect();
        if (colProperties == null || colProperties.isEmpty()) {
            return;
        }
        print0(ucase ? " OPTIONS (" : " options (");
        printAndAccept(colProperties, ", ");
        print0(ucase ? ")" : ")");
    }

    /** 输出 SQLStructDataType.Field 的 SQL 片段，涉及名称节点、SQL 数据类型、constraints 等。 */
    @Override
    public boolean visit(SQLStructDataType.Field x) {
        SQLName name = x.getName();
        if (name != null) {
            name.accept(this);
            print(' ');
        }
        SQLDataType dataType = x.getDataType();

        if (dataType != null) {
            dataType.accept(this);
        }

        if (!x.getConstraints().isEmpty()) {
            print(' ');
            printAndAccept(x.getConstraints(), ",");
        }

        if (!x.getOptions().isEmpty()) {
            print(' ');
            print0(ucase ? "OPTIONS (" : "options (");
            printAndAccept(x.getOptions(), ",");
            print0(ucase ? ")" : ")");
        }
        return false;
    }

    /** 将 CLUSTER BY 等 SQL 片段写入访问器的输出。 */
    protected void printClusteredBy(SQLCreateTableStatement x) {
        List<SQLSelectOrderByItem> clusteredBy = x.getClusteredBy();
        if (clusteredBy.isEmpty()) {
            return;
        }
        println();
        print0(ucase ? "CLUSTER BY " : "cluster by ");
        printAndAccept(clusteredBy, ",");
    }

    /** 将 LANGUAGE 等 SQL 片段写入访问器的输出。 */
    @Override
    protected void printCreateFunctionBody(SQLCreateFunctionStatement x) {
        printCreateFunctionReturns(x);

        String language = x.getLanguage();
        if (language != null) {
            println();
            print0(ucase ? "LANGUAGE " : "language ");
            print0(language);
        }
        List<SQLAssignItem> options = x.getOptions();
        printOptions(options);

        String wrappedSource = x.getWrappedSource();
        if (wrappedSource != null) {
            println();
            print0("AS \"\"\"");
            print0(wrappedSource);
            print0("\"\"\"");
        } else {
            SQLStatement block = x.getBlock();
            if (block != null) {
                println();
                print0(ucase ? "AS (" : "as (");
                block.accept(this);
                print(')');
            }
        }
    }

    /** 访问过程中复用 println、print0 处理本分支的数据。 */
    protected void printOptions(List<SQLAssignItem> options) {
        if (!options.isEmpty()) {
            println();
            print0(ucase ? "OPTIONS (" : "options (");
            printAndAccept(options, ",");
            print(')');
        }
    }

    /** 访问过程中复用 println、print 处理本分支的数据。 */
    protected void printCreateFunctionReturns(SQLCreateFunctionStatement x) {
        SQLDataType returnDataType = x.getReturnDataType();
        if (returnDataType == null) {
            return;
        }
        println();
        print(ucase ? "RETURNS " : "returns ");
        returnDataType.accept(this);
    }

    protected void printFetchFirst(SQLSelectQueryBlock x) {
        SQLLimit limit = x.getLimit();
        if (limit == null) {
            return;
        }
        println();
        limit.accept(this);
    }

    /** 访问过程中复用 println、print0 处理本分支的数据。 */
    protected void printLifeCycle(SQLExpr lifeCycle) {
        if (lifeCycle == null) {
            return;
        }
        println();
        print0(ucase ? "LIFECYCLE = " : "lifecycle = ");
        lifeCycle.accept(this);
    }

    /** 输出 BigQueryAssertStatement 的 SQL 片段，涉及表达式、as，此分支使用 ASSERT、AS 关键字。 */
    public boolean visit(BigQueryAssertStatement x) {
        print0(ucase ? "ASSERT " : "assert ");
        x.getExpr().accept(this);
        SQLCharExpr as = x.getAs();
        if (as != null) {
            println();
            print0(ucase ? "AS " : "as ");
            as.accept(this);
        }
        return false;
    }

    /** 输出 SQLCastExpr 的 SQL 片段，涉及 try、表达式、SQL 数据类型等。 */
    public boolean visit(SQLCastExpr x) {
        tryPrintLparen(x);
        if (x.isTry()) {
            print0(ucase ? "SAFE_CAST(" : "safe_cast(");
        } else {
            print0(ucase ? "CAST(" : "cast(");
        }
        x.getExpr().accept(this);
        print0(ucase ? " AS " : " as ");
        x.getDataType().accept(this);

        SQLExpr format = x.getFormat();
        if (format != null) {
            print0(ucase ? " FORMAT " : " format ");
            format.accept(this);
        }

        print0(")");
        tryPrintRparen(x);
        return false;
    }

    /** 访问过程中复用 print、println 处理本分支的数据。 */
    protected void printTableOption(SQLExpr name, SQLExpr value, int index) {
        if (index != 0) {
            print(",");
            println();
        }
        String key = name.toString();
        print0(key);
        print0(" = ");
        value.accept(this);
    }

    /** 将 DEFAULT COLLATE 等 SQL 片段写入访问器的输出。 */
    protected void printCollate(SQLCreateTableStatement x) {
        if (x instanceof BigQueryCreateTableStatement) {
            BigQueryCreateTableStatement bigQueryCreateTableStatement = (BigQueryCreateTableStatement) x;
            if (bigQueryCreateTableStatement.getCollate() != null) {
                println();
                print0(ucase ? "DEFAULT COLLATE " : "default collate ");
                bigQueryCreateTableStatement.getCollate().accept(this);
            }
        }
    }

    /** 输出 SQLAtTimeZoneExpr 的 SQL 片段，涉及表达式、timeZone。 */
    @Override
    public boolean visit(SQLAtTimeZoneExpr x) {
        x.getExpr().accept(this);
        SQLExpr timeZone = x.getTimeZone();
        print0(ucase ? " AT TIME ZONE " : " at time zone ");
        timeZone.accept(this);
        return false;
    }

    /** 输出 SQLAggregateExpr 的 SQL 片段，涉及实参列表、限定名的所属对象、函数或方法名等。 */
    @Override
    public boolean visit(SQLAggregateExpr x) {
        boolean parameterized = this.parameterized;
        if (x.methodNameHashCode64() == FnvHash.Constants.GROUP_CONCAT) {
            this.parameterized = false;
        }
        if (x.methodNameHashCode64() == FnvHash.Constants.COUNT) {
            List<SQLExpr> arguments = x.getArguments();
            if (arguments.size() == 1) {
                SQLExpr arg0 = arguments.get(0);
                if (arg0 instanceof SQLLiteralExpr) {
                    this.parameterized = false;
                }
            }
        }

        if (x.getOwner() != null) {
            printExpr(x.getOwner());
            print(".");
        }

        String methodName = x.getMethodName();
        print0(ucase ? methodName : methodName.toLowerCase());
        print('(');

        SQLAggregateOption option = x.getOption();
        if (option != null) {
            print0(option.toString());
            print(' ');
        }

        List<SQLExpr> arguments = x.getArguments();
        for (int i = 0, size = arguments.size(); i < size; ++i) {
            if (i != 0) {
                print0(", ");
            }
            printExpr(arguments.get(i), false);
        }

        if (x.isIgnoreNulls()) {
            print0(ucase ? " IGNORE NULLS" : " ignore nulls");
        }

        if (x.isRespectNulls()) {
            print0(ucase ? " RESPECT NULLS" : " respect nulls");
        }

        visitAggregateRest(x);

        print(')');

        SQLKeep keep = x.getKeep();
        if (keep != null) {
            print(' ');
            visit(keep);
        }

        SQLOver over = x.getOver();
        if (over != null) {
            print0(ucase ? " OVER " : " over ");
            over.accept(this);
        }

        final SQLName overRef = x.getOverRef();
        if (overRef != null) {
            print0(ucase ? " OVER " : " over ");
            overRef.accept(this);
        }

        final SQLExpr filter = x.getFilter();
        if (filter != null) {
            print0(ucase ? " FILTER (WHERE " : " filter (where ");
            printExpr(filter);
            print(')');
        }

        this.parameterized = parameterized;
        return false;
    }

    /** 输出 BigQueryCharExpr 的 SQL 片段，涉及 prefix、space、别名等。 */
    public boolean visit(BigQueryCharExpr x) {
        if (x.hasPrefix()) {
            print0(x.getPrefix());
        }
        if (x.isSpace()) {
            print0(" ");
        }
        if (!x.isAlias()) {
            print("'");
        }
        print(x.getText());
        if (!x.isAlias()) {
            print("'");
        }
        return false;
    }

    protected void printName0(String text) {
        if (text.length() > 1
                && text.charAt(0) != '`'
                && text.indexOf('-') != -1
        ) {
            appender.append('`');
            appender.append(text);
            appender.append('`');
            return;
        }
        super.printName0(text);
    }

    protected void printCreateViewAs(SQLCreateViewStatement x) {
        printOptions(x.getOptions());
        super.printCreateViewAs(x);
    }

    /** 输出 SQLIfStatement 的 SQL 片段，涉及条件表达式、语句列表、elseIfList 列表等，此分支使用 IF、THEN 等关键字。 */
    @Override
    public boolean visit(SQLIfStatement x) {
        print0(ucase ? "IF " : "if ");
        x.getCondition().accept(this);
        this.indentCount++;
        println();
        print0(ucase ? "THEN" : "then");
        println();
        for (int i = 0, size = x.getStatements().size(); i < size; ++i) {
            SQLStatement item = x.getStatements().get(i);
            item.accept(this);
            if (i != size - 1) {
                println();
            }
        }
        this.indentCount--;

        for (SQLIfStatement.ElseIf elseIf : x.getElseIfList()) {
            println();
            elseIf.accept(this);
        }

        if (x.getElseItem() != null) {
            println();
            x.getElseItem().accept(this);
        }
        println();
        print0(ucase ? "END IF" : "end if");
        return false;
    }

    /** 输出 BigQueryExecuteImmediateStatement 的 SQL 片段，涉及 USING 子句。 */
    public boolean visit(BigQueryExecuteImmediateStatement x) {
        super.visit(x);
        List<SQLAliasedExpr> using = x.getUsing();
        if (!using.isEmpty()) {
            print0(ucase ? " USING " : " using ");
            printAndAccept(using, ", ");
        }
        return false;
    }

    /** 输出 BigQueryCreateModelStatement 的 SQL 片段，涉及 IF NOT EXISTS 标志、替换标志、名称节点等，此分支使用 IF NOT EXISTS、OR REPLACE 等关键字。 */
    public boolean visit(BigQueryCreateModelStatement x) {
        print0(ucase ? " CREATE " : " create ");
        if (x.isIfNotExists()) {
            print0(ucase ? "IF NOT EXISTS " : "if not exists ");
        }
        if (x.isReplace()) {
            print0(ucase ? "OR REPLACE " : "or replace ");
        }
        print0(ucase ? "MODEL " : "model ");
        x.getName().accept(this);
        println();

        incrementIndent();
        println(ucase ? "OPTIONS (" : "options (");
        printlnAndAccept(x.getOptions(), ",");
        decrementIndent();
        println();
        println(')');

        print0(ucase ? "AS (" : "as (");
        incrementIndent();
        println();

        incrementIndent();
        println(ucase ? "TRAINING_DATA AS (" : "training_data AS (");
        x.getTrainingData().accept(this);
        decrementIndent();
        println();

        println("),");
        incrementIndent();
        println(ucase ? "CUSTOM_HOLIDAY AS (" : "custom_holiday AS (");
        x.getCustomHoliday().accept(this);
        decrementIndent();
        println();
        decrementIndent();
        println(")");
        print0(')');
        return false;
    }

    /** 输出 BigQueryModelExpr 的 SQL 片段，涉及名称节点，此分支使用 MODEL 关键字。 */
    public boolean visit(BigQueryModelExpr x) {
        print0(ucase ? "MODEL " : "model ");
        x.getName().accept(this);
        return false;
    }

    /** 输出 BigQueryTableExpr 的 SQL 片段，涉及名称节点，此分支使用 TABLE 关键字。 */
    public boolean visit(BigQueryTableExpr x) {
        print0(ucase ? "TABLE " : "table ");
        x.getName().accept(this);
        return false;
    }

    /**
     * 输出 SQLCreateProcedureStatement 的 SQL 片段，涉及 orReplace、名称节点、参数列表等，此分支使用 CREATE OR REPLACE PROCEDURE、CREATE PROCEDURE 关键字。
     */
    @Override
    public boolean visit(SQLCreateProcedureStatement x) {
        if (x.isOrReplace()) {
            print0(ucase ? "CREATE OR REPLACE PROCEDURE " : "create or replace procedure ");
        } else {
            print0(ucase ? "CREATE PROCEDURE " : "create procedure ");
        }
        x.getName().accept(this);

        int paramSize = x.getParameters().size();
        if (paramSize > 0) {
            print0(" (");
            this.indentCount++;
            println();
            for (int i = 0; i < paramSize; ++i) {
                if (i != 0) {
                    print(',');
                    println();
                }
                x.getParameters().get(i).accept(this);
            }
            this.indentCount--;
            println();
            print(')');
        }

        SQLStatement block = x.getBlock();
        if (block != null) {
            println();
            block.accept(this);
        }
        return false;
    }

    /** 输出 BigQueryExportDataStatement 的 SQL 片段，涉及连接对象、选项集合、asSelect，此分支使用 EXPORT DATA 关键字。 */
    public boolean visit(BigQueryExportDataStatement x) {
        print0(ucase ? "EXPORT DATA" : "export data");

        SQLExprTableSource connection = x.getConnection();
        if (connection != null) {
            print0(ucase ? " WITH CONNECTION " : " with connection ");
            connection.accept(this);
        }

        println();
        print0(ucase ? "OPTIONS (" : "options (");
        printAndAccept(x.getOptions(), ",");
        print(')');

        SQLStatement asSelect = x.getAsSelect();
        if (asSelect != null) {
            println();
            print0(ucase ? "AS (" : "as (");
            asSelect.accept(this);
            print(')');
        }

        return false;
    }
}
