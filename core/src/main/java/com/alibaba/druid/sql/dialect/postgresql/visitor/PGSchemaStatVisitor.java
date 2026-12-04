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
package com.alibaba.druid.sql.dialect.postgresql.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLSelectStatement;
import com.alibaba.druid.sql.ast.statement.SQLTableSource;
import com.alibaba.druid.sql.dialect.postgresql.ast.expr.PGTypeCastExpr;
import com.alibaba.druid.sql.dialect.postgresql.ast.stmt.*;
import com.alibaba.druid.sql.repository.SchemaRepository;
import com.alibaba.druid.sql.visitor.SchemaStatVisitor;
import com.alibaba.druid.stat.TableStat;
import com.alibaba.druid.stat.TableStat.Mode;
import com.alibaba.druid.util.PGUtils;

/** 遍历 postgresql 方言语法树，提取涉及的表、列或条件，供模式统计使用。 */
public class PGSchemaStatVisitor extends SchemaStatVisitor implements PGASTVisitor {
    /** 构造时将 postgresql 方言传给父类作为解析或输出上下文。 */
    public PGSchemaStatVisitor() {
        super(DbType.postgresql);
    }

    /** 通过父类构造入口传递 repository。 */
    public PGSchemaStatVisitor(SchemaRepository repository) {
        super(repository);
    }

    /** 读取保存在 DbType.postgresql 的 DbType 值。 */
    @Override
    public DbType getDbType() {
        return DbType.postgresql;
    }

    /** 访问 PGDeleteStatement 时读取 with、USING 子句、表名等，由此处理该语法分支。 */
    @Override
    public boolean visit(PGDeleteStatement x) {
        if (repository != null
                && x.getParent() == null) {
            repository.resolve(x);
        }

        if (x.getWith() != null) {
            x.getWith().accept(this);
        }

        SQLTableSource using = x.getUsing();
        if (using != null) {
            using.accept(this);
        }

        x.putAttribute("_original_use_mode", getMode());
        setMode(x, Mode.Delete);

        TableStat stat = getTableStat(x.getTableName());
        stat.incrementDeleteCount();

        accept(x.getWhere());

        return false;
    }

    /** 访问 PGInsertStatement 时读取 with、表名、列清单等，由此处理该语法分支。 */
    @Override
    public boolean visit(PGInsertStatement x) {
        if (repository != null
                && x.getParent() == null) {
            repository.resolve(x);
        }

        if (x.getWith() != null) {
            x.getWith().accept(this);
        }

        x.putAttribute("_original_use_mode", getMode());
        setMode(x, Mode.Insert);

        SQLName tableName = x.getTableName();
        {
            TableStat stat = getTableStat(tableName);
            stat.incrementInsertCount();
        }

        accept(x.getColumns());
        accept(x.getQuery());

        return false;
    }

    /** 离开 PGSelectStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGSelectStatement x) {
    }

    /** 把 PGSelectStatement 的访问分派到匹配的 visit 重载，由专门实现决定是否继续遍历。 */
    @Override
    public boolean visit(PGSelectStatement x) {
        return visit((SQLSelectStatement) x);
    }

    /** 由 PGUtils.isPseudoColumn 完成返回值计算。 */
    public boolean isPseudoColumn(long hash) {
        return PGUtils.isPseudoColumn(hash);
    }

    /** 访问 PGUpdateStatement 时读取 with、表名、FROM 子句中的数据来源等，由此处理该语法分支。 */
    @Override
    public boolean visit(PGUpdateStatement x) {
        if (repository != null
                && x.getParent() == null) {
            repository.resolve(x);
        }

        if (x.getWith() != null) {
            x.getWith().accept(this);
        }

        TableStat stat = getTableStat(x.getTableName());
        stat.incrementUpdateCount();

        accept(x.getFrom());

        accept(x.getItems());
        accept(x.getWhere());

        return false;
    }

    /** 访问 PGTypeCastExpr 时读取表达式，由此处理该语法分支。 */
    @Override
    public boolean visit(PGTypeCastExpr x) {
        x.getExpr().accept(this);
        return false;
    }

    /** 访问 PGShowStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(PGShowStatement x) {
        return false;
    }

    /** 访问 PGStartTransactionStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(PGStartTransactionStatement x) {
        return false;
    }

    /** 访问 PGEndTransactionStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(PGEndTransactionStatement x) {
        return false;
    }
    /** 访问 PGConnectToStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(PGConnectToStatement x) {
        return false;
    }

    /** 访问 PGCreateSchemaStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(PGCreateSchemaStatement x) {
        return false;
    }

    /** 访问 PGDropSchemaStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(PGDropSchemaStatement x) {
        return false;
    }

    /** 访问 PGAlterSchemaStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(PGAlterSchemaStatement x) {
        return false;
    }

}
