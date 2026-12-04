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
package com.alibaba.druid.wall.spi;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLDeleteStatement;
import com.alibaba.druid.sql.ast.statement.SQLInsertStatement;
import com.alibaba.druid.sql.ast.statement.SQLUpdateStatement;
import com.alibaba.druid.sql.dialect.postgresql.ast.stmt.PGDeleteStatement;
import com.alibaba.druid.sql.dialect.postgresql.ast.stmt.PGInsertStatement;
import com.alibaba.druid.sql.dialect.postgresql.ast.stmt.PGSelectQueryBlock;
import com.alibaba.druid.sql.dialect.postgresql.ast.stmt.PGUpdateStatement;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;
import com.alibaba.druid.wall.WallProvider;
import com.alibaba.druid.wall.WallVisitor;

/** 接收通用 SQL 语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public class PGWallVisitor extends WallVisitorBase implements WallVisitor, PGASTVisitor {
    /** 通过父类构造入口传递 provider。 */
    public PGWallVisitor(WallProvider provider) {
        super(provider);
    }

    /** 读取保存在 DbType.postgresql 的 DbType 值。 */
    @Override
    public DbType getDbType() {
        return DbType.postgresql;
    }

    @Override
    public boolean isDenyTable(String name) {
        if (!config.isTableCheck()) {
            return false;
        }

        name = WallVisitorUtils.form(name);
        if (name.startsWith("v$") || name.startsWith("v_$")) {
            return true;
        }
        return !this.provider.checkDenyTable(name);
    }

    /** 处理 PGSelectQueryBlock 节点时，将相应步骤交给 checkSelect。 */
    @Override
    public boolean visit(PGSelectQueryBlock x) {
        WallVisitorUtils.checkSelect(this, x);
        return true;
    }

    /** 处理 PGDeleteStatement 节点时，将相应步骤交给 checkReadOnly。 */
    @Override
    public boolean visit(PGDeleteStatement x) {
        WallVisitorUtils.checkReadOnly(this, x.getFrom());
        return visit((SQLDeleteStatement) x);
    }

    /** 复用同名重载，实际传入 (SQLUpdateStatement) x。 */
    @Override
    public boolean visit(PGUpdateStatement x) {
        return visit((SQLUpdateStatement) x);
    }

    /** 复用同名重载，实际传入 (SQLInsertStatement) x。 */
    @Override
    public boolean visit(PGInsertStatement x) {
        return visit((SQLInsertStatement) x);
    }
}
