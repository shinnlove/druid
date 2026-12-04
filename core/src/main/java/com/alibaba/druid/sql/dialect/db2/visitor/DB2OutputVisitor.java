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
package com.alibaba.druid.sql.dialect.db2.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.expr.*;
import com.alibaba.druid.sql.ast.statement.SQLAlterTableAddColumn;
import com.alibaba.druid.sql.ast.statement.SQLColumnDefinition;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.dialect.db2.Db2;
import com.alibaba.druid.sql.dialect.db2.ast.stmt.*;
import com.alibaba.druid.sql.visitor.SQLASTOutputVisitor;

/** 将 db2 方言语法树输出为 SQL。visit 重载按节点类型选取关键字、子句顺序和标点，调用方可以沿具体节点跟踪输出。 */
public class DB2OutputVisitor extends SQLASTOutputVisitor implements DB2ASTVisitor {
    /** 构造时将 db2 方言传给父类作为解析或输出上下文。 */
    public DB2OutputVisitor(StringBuilder appender) {
        super(appender, DbType.db2, Db2.DIALECT);
    }

    /** 构造时将 db2 方言传给父类作为解析或输出上下文。 */
    public DB2OutputVisitor(StringBuilder appender, boolean parameterized) {
        super(appender, DbType.db2, Db2.DIALECT, parameterized);
    }

    /** 输出 DB2SelectQueryBlock 的 SQL 片段，涉及 forReadOnly、isolation、lockRequest 等，此分支使用 FOR READ ONLY、WITH 等关键字。 */
    @Override
    public boolean visit(DB2SelectQueryBlock x) {
        this.visit((SQLSelectQueryBlock) x);

        if (x.isForReadOnly()) {
            println();
            print0(ucase ? "FOR READ ONLY" : "for read only");
        }

        if (x.getIsolation() != null) {
            println();
            print0(ucase ? "WITH " : "with ");
            print0(x.getIsolation().name());
            if (x.getLockRequest() != null) {
                println();
                print0(ucase ? "USE AND KEEP " + x.getLockRequest().name() + " LOCKS" : "use and keep " + x.getLockRequest().name().toLowerCase() + " locks");
            }
        }

        if (x.getOptimizeFor() != null) {
            println();
            print0(ucase ? "OPTIMIZE FOR " : "optimize for ");
            x.getOptimizeFor().accept(this);
        }

        return false;
    }

    /** 离开 DB2SelectQueryBlock 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(DB2SelectQueryBlock x) {
    }

    /** 输出 DB2ValuesStatement 的 SQL 片段，涉及表达式，此分支使用 VALUES 关键字。 */
    @Override
    public boolean visit(DB2ValuesStatement x) {
        print0(ucase ? "VALUES " : "values ");
        x.getExpr().accept(this);
        return false;
    }

    /** 离开 DB2ValuesStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(DB2ValuesStatement x) {
    }

    /**
     * 输出 DB2CreateTableStatement 的 SQL 片段，涉及 dataCaptureNone、dataCaptureChanges、tablespace 等，此分支使用 DATA CAPTURE NONE、DATA CAPTURE CHANGES 等关键字。
     */
    @Override
    public boolean visit(DB2CreateTableStatement x) {
        printCreateTable(x, true);

        if (x.isDataCaptureNone()) {
            println();
            print("DATA CAPTURE NONE");
        } else if (x.isDataCaptureChanges()) {
            println();
            print("DATA CAPTURE CHANGES");
        }

        SQLName tablespace = x.getTablespace();
        if (tablespace != null) {
            println();
            print("IN ");
            tablespace.accept(this);
        }

        SQLName indexIn = x.getIndexIn();
        if (indexIn != null) {
            println();
            print("INDEX IN ");
            indexIn.accept(this);
        }

        SQLName database = x.getDatabase();
        if (database != null) {
            println();
            print("IN DATABASE ");
            database.accept(this);
        }

        SQLName validproc = x.getValidproc();
        if (validproc != null) {
            println();
            print("VALIDPROC ");
            validproc.accept(this);
        }

        printPartitionBy(x);

        Boolean compress = x.getCompress();
        if (compress != null) {
            println();
            if (compress.booleanValue()) {
                print0(ucase ? "COMPRESS YES" : "compress yes");
            } else {
                print0(ucase ? "COMPRESS NO" : "compress no");
            }
        }

        if (x.isWithData()) {
            println();
            print0(ucase ? "WITH DATA" : "with data");
        } else if (x.isWithNoData()) {
            println();
            print0(ucase ? "WITH NO DATA" : "with no data");
        }

        return false;
    }

    /** 离开 DB2CreateTableStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(DB2CreateTableStatement x) {
    }

    /** 输出 DB2CreateSchemaStatement 的 SQL 片段，涉及模式名，此分支使用 CREATE SCHEMA 关键字。 */
    @Override
    public boolean visit(DB2CreateSchemaStatement x) {
        printUcase("CREATE SCHEMA ");
        if (x.getSchemaName() != null) {
            x.getSchemaName().accept(this);
        }

        return false;
    }

    /** 离开 DB2CreateSchemaStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(DB2CreateSchemaStatement x) {
    }

    /** 输出 DB2DropSchemaStatement 的 SQL 片段，涉及 IF EXISTS 标志、模式名、级联标志等，此分支使用 DROP SCHEMA、IF EXISTS 关键字。 */
    @Override
    public boolean visit(DB2DropSchemaStatement x) {
        printUcase("DROP SCHEMA ");

        if (x.isIfExists()) {
            printUcase("IF EXISTS ");
        }

        if (x.getSchemaName() != null) {
            x.getSchemaName().accept(this);
        }

        if (x.isCascade()) {
            print0(ucase ? " CASCADE" : " cascade");
        }
        if (x.isRestrict()) {
            print0(ucase ? " RESTRICT" : " restrict");
        }

        return false;
    }

    /** 离开 DB2DropSchemaStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(DB2DropSchemaStatement x) {
    }

    /** 将 CONCAT 等 SQL 片段写入访问器的输出。 */
    protected void printOperator(SQLBinaryOperator operator) {
        if (operator == SQLBinaryOperator.Concat) {
            print0(ucase ? "CONCAT" : "concat");
        } else {
            print0(ucase ? operator.name : operator.nameLCase);
        }
    }

    /** 输出 SQLIntervalExpr 的 SQL 片段，涉及值、unit。 */
    public boolean visit(SQLIntervalExpr x) {
        SQLExpr value = x.getValue();
        if (value instanceof SQLLiteralExpr || value instanceof SQLName || value instanceof SQLVariantRefExpr) {
            value.accept(this);
        } else {
            print('(');
            value.accept(this);
            print(')');
        }

        SQLIntervalUnit unit = x.getUnit();
        if (unit != null) {
            print(' ');
            print0(ucase ? unit.name : unit.nameLCase);
            print(ucase ? 'S' : 's');
        }
        return false;
    }

    /**
     * 输出 SQLColumnDefinition.Identity 的 SQL 片段，涉及 seed、increment、minValue 等，此分支使用 GENERATED ALWAYS AS IDENTITY、START WITH 等关键字。
     */
    public boolean visit(SQLColumnDefinition.Identity x) {
        print0(ucase ? "GENERATED ALWAYS AS IDENTITY" : "generated always as identity");

        final Integer seed = x.getSeed();
        final Integer increment = x.getIncrement();
        final Integer minValue = x.getMinValue();
        final Integer maxValue = x.getMaxValue();

        if (seed != null || increment != null || x.isCycle() || minValue != null || maxValue != null) {
            print0(" (");
        }

        if (seed != null) {
            print0(ucase ? "START WITH " : "start with ");
            print(seed);
        }

        if (increment != null) {
            if (seed != null) {
                print0(", ");
            }
            print0(ucase ? "INCREMENT BY " : "increment by ");
            print(increment);
        }

        if (x.isCycle()) {
            if (seed != null || increment != null) {
                print0(", ");
            }
            print0(ucase ? "CYCLE" : "cycle");
        }

        if (minValue != null) {
            if (seed != null || increment != null || x.isCycle()) {
                print0(", ");
            }
            print0(ucase ? "MINVALUE " : "minvalue ");
            print(minValue);
        }

        if (maxValue != null) {
            if (seed != null || increment != null || x.isCycle() || minValue != null) {
                print0(", ");
            }
            print0(ucase ? "MAXVALUE " : "maxvalue ");
            print(maxValue);
        }

        if (seed != null || increment != null || x.isCycle() || minValue != null || maxValue != null) {
            print(')');
        }

        return false;
    }

    /** 输出 SQLAlterTableAddColumn 的 SQL 片段，涉及列清单，此分支使用 ADD COLUMNS 关键字。 */
    @Override
    public boolean visit(SQLAlterTableAddColumn x) {
        print0(ucase ? "ADD COLUMNS " : "add columns ");
        printAndAccept(x.getColumns(), ", ");
        return false;
    }
}
