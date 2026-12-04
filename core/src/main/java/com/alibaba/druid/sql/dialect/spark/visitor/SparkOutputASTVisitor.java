/**
 * Alipay.com Inc.
 * Copyright (c) 2004-2018 All Rights Reserved.
 */
package com.alibaba.druid.sql.dialect.spark.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLDialect;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.expr.SQLHexExpr;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.ast.statement.SQLSelect;
import com.alibaba.druid.sql.dialect.hive.visitor.HiveOutputVisitor;
import com.alibaba.druid.sql.dialect.spark.Spark;
import com.alibaba.druid.sql.dialect.spark.ast.SparkCreateTableStatement;
import com.alibaba.druid.sql.dialect.spark.ast.stmt.SparkCacheTableStatement;
import com.alibaba.druid.sql.dialect.spark.ast.stmt.SparkCreateScanStatement;
import com.alibaba.druid.sql.visitor.ExportParameterVisitorUtils;

import java.util.Map;
import java.util.Map.Entry;

/**
 * 接收 spark 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。
 *
 * @author peiheng.qph
 * @version $Id: SparkOutputVisitor.java, v 0.1 2018年09月17日 10:40 peiheng.qph Exp $
 */
public class SparkOutputASTVisitor extends HiveOutputVisitor implements SparkASTVisitor {
    /** 通过父类构造入口传递 appender, dbType, dialect。 */
    public SparkOutputASTVisitor(StringBuilder appender, DbType dbType, SQLDialect dialect) {
        super(appender, dbType, dialect);
    }

    /** 构造时将 spark 方言传给父类作为解析或输出上下文。 */
    public SparkOutputASTVisitor(StringBuilder appender) {
        super(appender, DbType.spark, Spark.DIALECT);
    }

    //add using statment

    /** 把 SQLCreateTableStatement 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    @Override
    public boolean visit(SQLCreateTableStatement x) {
        if (x instanceof SparkCreateTableStatement) {
            return visit((SparkCreateTableStatement) x);
        }
        return super.visit(x);
    }

    /** 输出 SparkCreateTableStatement 的 SQL 片段，涉及 IF NOT EXISTS 标志、名称节点、注释等，此分支使用 CREATE、TABLE IF NOT EXISTS 等关键字。 */
    @Override
    public boolean visit(SparkCreateTableStatement x) {
        print0(ucase ? "CREATE " : "create ");

        printCreateTableFeatures(x);

        if (x.isIfNotExists()) {
            print0(ucase ? "TABLE IF NOT EXISTS " : "table if not exists ");
        } else {
            print0(ucase ? "TABLE " : "table ");
        }

        x.getName().accept(this);
        printCreateTableLike(x);
        printTableElementsWithComment(x);
        printUsing(x);

        printComment(x.getComment());
        printPartitionedBy(x);
        printClusteredBy(x);
        printSortedBy(x.getSortedBy());
        printIntoBuckets(x.getBuckets());
        printStoredAs(x);
        printSelectAs(x, true);
        printTableOptions(x);
        printLocation(x);
        return false;
    }

    /** 将 USING 等 SQL 片段写入访问器的输出。 */
    protected void printUsing(SparkCreateTableStatement x) {
        if (x.getDatasource() != null) {
            println();
            print0(ucase ? "USING " : "using ");
            print0(x.getDatasource().toString());
        }
    }

    /** 访问过程中复用 println、print0 处理本分支的数据。 */
    protected void printTableOptions(SparkCreateTableStatement x) {
        Map<String, SQLObject> serdeProperties = x.getSerdeProperties();
        if (serdeProperties.size() > 0) {
            println();
            print0(ucase ? "TBLPROPERTIES (" : "tblproperties (");
            String seperator = "";
            for (Entry<String, SQLObject> entry : serdeProperties.entrySet()) {
                print0("'" + entry.getKey() + "'='");
                entry.getValue().accept(this);
                print0("'" + seperator);
                seperator = ",";
            }
            print(')');
        }
    }

    /** 输出 SQLHexExpr 的 SQL 片段，涉及 hex。 */
    @Override
    public boolean visit(SQLHexExpr x) {
        if (this.parameterized) {
            print('?');
            incrementReplaceCunt();

            if (this.parameters != null) {
                ExportParameterVisitorUtils.exportParameter(this.parameters, x);
            }
            return false;
        }

        print0("x'");
        print0(x.getHex());
        print('\'');
        return false;
    }

    /** 输出 SparkCreateScanStatement 的 SQL 片段，涉及名称节点、ON 条件、USING 子句等，此分支使用 CREATE、SCAN 等关键字。 */
    public boolean visit(SparkCreateScanStatement x) {
        print0(ucase ? "CREATE " : "create ");
        print0(ucase ? "SCAN " : "scan ");

        x.getName().accept(this);
        if (x.getOn() != null) {
            print0(ucase ? " ON " : " on ");
            x.getOn().accept(this);
        }

        SQLExpr using = x.getUsing();
        if (using != null) {
            println();
            print0(ucase ? "USING " : "using ");
            printExpr(using);
        }

        if (x.getOptions().size() > 0) {
            print0(ucase ? " OPTIONS (" : " options (");
            printAndAccept(x.getOptions(), ", ");
            print(')');
        }

        return false;
    }

    /** 输出 SparkCacheTableStatement 的 SQL 片段，涉及 lazy、名称节点、选项集合等，此分支使用 CACHE、TABLE 关键字。 */
    public boolean visit(SparkCacheTableStatement x) {
        print0(ucase ? "CACHE " : "cache ");
        if (x.isLazy()) {
            print0(ucase ? " LAZY " : " lazy ");
        }
        print0(ucase ? "TABLE " : "table ");
        x.getName().accept(this);

        if (x.getOptions().size() > 0) {
            print0(ucase ? " OPTIONS (" : " options (");
            printAndAccept(x.getOptions(), ", ");
            print(')');
        }

        if (x.isAs()) {
            print0(ucase ? " AS " : " as ");
        }

        SQLSelect query = x.getQuery();
        if (query != null) {
            print(' ');
            query.accept(this);
        }

        return false;
    }
}
