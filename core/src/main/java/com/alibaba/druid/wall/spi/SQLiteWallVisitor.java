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
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.dialect.sqlite.visitor.SQLiteASTVisitor;
import com.alibaba.druid.wall.WallProvider;
import com.alibaba.druid.wall.WallVisitor;

/** 接收通用 SQL 语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public class SQLiteWallVisitor extends WallVisitorBase implements WallVisitor, SQLiteASTVisitor {
    /** 通过父类构造入口传递 provider。 */
    public SQLiteWallVisitor(WallProvider provider) {
        super(provider);
    }

    /** 读取保存在 DbType.sqlite 的 DbType 值。 */
    @Override
    public DbType getDbType() {
        return DbType.sqlite;
    }

    public boolean visit(SQLIdentifierExpr x) {
        return true;
    }
}
