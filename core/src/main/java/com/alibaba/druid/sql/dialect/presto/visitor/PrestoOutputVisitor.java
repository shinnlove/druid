/*
 * Copyright 1999-2017 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.druid.sql.dialect.presto.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLDialect;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLLimit;
import com.alibaba.druid.sql.ast.expr.SQLArrayExpr;
import com.alibaba.druid.sql.ast.expr.SQLDecimalExpr;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.statement.*;
import com.alibaba.druid.sql.dialect.presto.Presto;
import com.alibaba.druid.sql.dialect.presto.ast.PrestoColumnWith;
import com.alibaba.druid.sql.dialect.presto.ast.PrestoDateTimeExpr;
import com.alibaba.druid.sql.dialect.presto.ast.stmt.PrestoAlterFunctionStatement;
import com.alibaba.druid.sql.dialect.presto.ast.stmt.PrestoAlterSchemaStatement;
import com.alibaba.druid.sql.dialect.presto.ast.stmt.PrestoDeallocatePrepareStatement;
import com.alibaba.druid.sql.dialect.presto.ast.stmt.PrestoExecuteStatement;
import com.alibaba.druid.sql.dialect.presto.ast.stmt.PrestoPrepareStatement;
import com.alibaba.druid.sql.visitor.SQLASTOutputVisitor;

import java.math.BigDecimal;

/**
 * 将 presto 方言语法树输出为 SQL。visit 重载按节点类型选取关键字、子句顺序和标点，调用方可以沿具体节点跟踪输出。
 *
 * presto 的输出的视图信息
 *
 * @author zhangcanlong
 * @since 2022-01-07
 */
public class PrestoOutputVisitor extends SQLASTOutputVisitor implements PrestoASTVisitor {
    /** 以 appender, DbType.presto 委托给同类构造入口，复用其初始化逻辑。 */
    public PrestoOutputVisitor(StringBuilder appender) {
        this(appender, DbType.presto);
    }

    /** 通过父类构造入口传递 appender, dbType, Presto.DIALECT。 */
    public PrestoOutputVisitor(StringBuilder appender, DbType dbType) {
        super(appender, dbType, Presto.DIALECT);
    }

    /** 通过父类构造入口传递 appender, dbType, dialect。 */
    public PrestoOutputVisitor(StringBuilder appender, DbType dbType, SQLDialect dialect) {
        super(appender, dbType, dialect);
    }

    /** 以 appender, DbType.presto, Presto.DIALECT, parameterized 委托给同类构造入口，复用其初始化逻辑。 */
    public PrestoOutputVisitor(StringBuilder appender, boolean parameterized) {
        this(appender, DbType.presto, Presto.DIALECT, parameterized);
    }

    /** 通过父类构造入口传递 appender, dbType, dialect, parameterized。 */
    public PrestoOutputVisitor(StringBuilder appender, DbType dbType, SQLDialect dialect, boolean parameterized) {
        super(appender, dbType, dialect, parameterized);
    }

    /** 输出 SQLLimit 的 SQL 片段，涉及偏移量、行数。 */
    @Override
    public boolean visit(SQLLimit x) {
        if (x.getOffset() != null) {
            this.print0(this.ucase ? " OFFSET " : " offset ");
            x.getOffset().accept(this);
        }
        this.print0(this.ucase ? " LIMIT " : " limit ");
        x.getRowCount().accept(this);
        return false;
    }

    /** 输出 SQLDecimalExpr 的 SQL 片段，涉及值。 */
    public boolean visit(SQLDecimalExpr x) {
        BigDecimal value = x.getValue();
        print0(ucase ? "DECIMAL '" : "decimal '");
        print(value.toString());
        print('\'');

        return false;
    }

    /** 输出 SQLCreateTableStatement 的 SQL 片段。 */
    @Override
    public boolean visit(SQLCreateTableStatement x) {
        /*
            https://prestodb.io/docs/current/sql/create-table.html
            CREATE TABLE [ IF NOT EXISTS ]
            table_name (
              { column_name data_type [ COMMENT comment ] [ WITH ( property_name = expression [, ...] ) ]
              | LIKE existing_table_name [ { INCLUDING | EXCLUDING } PROPERTIES ] }
              [, ...]
            )
            [ COMMENT table_comment ]
            [ WITH ( property_name = expression [, ...] ) ]

            https://prestodb.io/docs/current/sql/create-table-as.html
            CREATE TABLE [ IF NOT EXISTS ] table_name [ ( column_alias, ... ) ]
            [ COMMENT table_comment ]
            [ WITH ( property_name = expression [, ...] ) ]
            AS query
            [ WITH [ NO ] DATA ]
         */

        printCreateTable(x, false);
        printTableOptions(x);
        printSelectAs(x, true);
        return false;
    }

    /** 访问过程中复用 print、println 处理本分支的数据。 */
    @Override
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

    /**
     * 输出 PrestoAlterFunctionStatement 的 SQL 片段，涉及名称节点、calledOnNullInput、returnsNullOnNullInput，此分支使用 ALTER FUNCTION 关键字。
     */
    @Override
    public boolean visit(PrestoAlterFunctionStatement x) {
        print0(ucase ? "ALTER FUNCTION " : "alter function ");
        x.getName().accept(this);

        if (x.isCalledOnNullInput()) {
            print0(" CALLED ON NULL INPUT");
        }

        if (x.isReturnsNullOnNullInput()) {
            print0(" RETURNS NULL ON NULL INPUT");
        }
        return false;
    }

    /** 输出 PrestoAlterSchemaStatement 的 SQL 片段，涉及模式名、newName，此分支使用 ALTER SCHEMA 关键字。 */
    @Override
    public boolean visit(PrestoAlterSchemaStatement x) {
        print0(ucase ? "ALTER SCHEMA " : "alter achema ");
        x.getSchemaName().accept(this);

        print0(ucase ? " RENAME TO " : " rename to ");
        x.getNewName().accept(this);
        return false;
    }

    /** 访问过程中复用 println、print0 处理本分支的数据。 */
    @Override
    protected void printTableOptionsPrefix(SQLCreateTableStatement x) {
        println();
        print0(ucase ? "WITH (" : "with (");
        incrementIndent();
        println();
    }

    /** 输出 SQLArrayExpr 的 SQL 片段，涉及表达式、值列表，此分支使用 ARRAY 关键字。 */
    @Override
    public boolean visit(SQLArrayExpr x) {
        SQLExpr expr = x.getExpr();
        // ARRAY[...] constructor vs subscript access base[...] (e.g. col['k']); see issue #6631
        boolean arrayKeyword = expr == null
                || (expr instanceof SQLIdentifierExpr
                    && "ARRAY".equalsIgnoreCase(((SQLIdentifierExpr) expr).getName()));
        if (arrayKeyword) {
            print0(ucase ? "ARRAY[" : "array[");
        } else {
            expr.accept(this);
            print('[');
        }
        printAndAccept(x.getValues(), ", ");
        print(']');
        return false;
    }

    /** 输出 PrestoPrepareStatement 的 SQL 片段，涉及名称节点、查询节点、insert，此分支使用 PREPARE 关键字。 */
    @Override
    public boolean visit(PrestoPrepareStatement x) {
        print0(ucase ? "PREPARE " : "prepare ");
        x.getName().accept(this);
        print0(ucase ? " FROM " : " from ");
        if (x.getSelect() != null) {
            x.getSelect().accept(this);
        } else if (x.getInsert() != null) {
            x.getInsert().accept(this);
        }
        return false;
    }

    /** 输出 PrestoExecuteStatement 的 SQL 片段，涉及 statementName、参数列表，此分支使用 EXECUTE 关键字。 */
    @Override
    public boolean visit(PrestoExecuteStatement x) {
        print0(ucase ? "EXECUTE " : "execute ");
        x.getStatementName().accept(this);
        if (x.getParameters().size() > 0) {
            print0(ucase ? " USING " : " using ");
            printAndAccept(x.getParameters(), ", ");
        }
        return false;
    }

    /** 输出 PrestoDeallocatePrepareStatement 的 SQL 片段，涉及 statementName，此分支使用 DEALLOCATE PREPARE 关键字。 */
    @Override
    public boolean visit(PrestoDeallocatePrepareStatement x) {
        print0(ucase ? "DEALLOCATE PREPARE " : "deallocate prepare ");
        x.getStatementName().accept(this);
        return false;
    }

    /** 输出 PrestoColumnWith 的 SQL 片段，涉及 properties。 */
    @Override
    public boolean visit(PrestoColumnWith x) {
        print0(ucase ? "WITH(" : "with(");
        printAndAccept(x.getProperties(), ",");
        print0(")");
        return false;
    }

    /** 输出 PrestoDateTimeExpr 的 SQL 片段，涉及表达式、timeZone。 */
    @Override
    public boolean visit(PrestoDateTimeExpr x) {
        x.getExpr().accept(this);
        SQLExpr timeZone = x.getTimeZone();
        print0(ucase ? " AT TIME ZONE " : " at time zone ");
        timeZone.accept(this);
        return false;
    }

    /** 将 ARRAY 等 SQL 片段写入访问器的输出。 */
    public void printArrayExprPrefix() {
        print0(ucase ? "ARRAY" : "array");
    }
}
