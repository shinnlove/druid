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
package com.alibaba.druid.sql.dialect.sqlserver.ast.expr;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.expr.SQLPropertyExpr;
import com.alibaba.druid.sql.ast.statement.SQLColumnDefinition;
import com.alibaba.druid.sql.dialect.sqlserver.ast.SQLServerObjectImpl;
import com.alibaba.druid.sql.dialect.sqlserver.visitor.SQLServerASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;
import com.alibaba.druid.util.FnvHash;

import java.util.Collections;
import java.util.List;

/** sqlserver 方言的 SERVER OBJECT REFERENCE 表达式节点，保存 server、数据库名、模式名等。 */
public class SQLServerObjectReferenceExpr extends SQLServerObjectImpl implements SQLServerExpr, SQLName {
    private String server;
    private String database;
    private String schema;

    protected long schemaHashCode64;
    protected long hashCode64;

    public SQLServerObjectReferenceExpr() {
    }

    /** 根据运行时类型分别处理 SQLIdentifierExpr、SQLPropertyExpr，对应分支可在此方法中定位。 */
    public SQLServerObjectReferenceExpr(SQLExpr owner) {
        if (owner instanceof SQLIdentifierExpr) {
            this.database = ((SQLIdentifierExpr) owner).getName();
        } else if (owner instanceof SQLPropertyExpr) {
            SQLPropertyExpr propExpr = (SQLPropertyExpr) owner;

            this.server = ((SQLIdentifierExpr) propExpr.getOwner()).getName();
            this.database = propExpr.getName();
        } else {
            throw new IllegalArgumentException(owner.toString());
        }
    }

    public String getSimpleName() {
        if (schema != null) {
            return schema;
        }

        if (database != null) {
            return database;
        }
        return server;
    }

    /** 将通用访问器分派到 SQLServerASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        if (v instanceof SQLServerASTVisitor) {
            accept0((SQLServerASTVisitor) v);
        }
    }

    /** 将当前 SQLServerObjectReferenceExpr 交给 SQLServerASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(SQLServerASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    public void output(StringBuilder buf) {
        boolean flag = false;
        if (server != null) {
            buf.append(server);
            flag = true;
        }

        if (flag) {
            buf.append('.');
        }
        if (database != null) {
            buf.append(database);
            flag = true;
        }

        if (flag) {
            buf.append('.');
        }

        if (schema != null) {
            buf.append(schema);
            flag = true;
        }
    }

    /** 返回 server 字段，同一属性也由 SQLServerObjectReferenceExpr 访问。 */
    public String getServer() {
        return server;
    }

    /** 更新 server，同一字段也在 SQLServerObjectReferenceExpr 中使用。 */
    public void setServer(String server) {
        this.server = server;
    }

    /** 读取数据库名，结果来自当前对象的 database 字段。 */
    public String getDatabase() {
        return database;
    }

    /** 更新数据库名，后续读取使用当前字段 database。 */
    public void setDatabase(String database) {
        this.database = database;
    }

    /** 读取模式名，结果来自当前对象的 schema 字段。 */
    public String getSchema() {
        return schema;
    }

    /** 更新模式名，后续读取使用当前字段 schema。 */
    public void setSchema(String schema) {
        this.schema = schema;
    }

    /** 构造 SQLServerObjectReferenceExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLServerObjectReferenceExpr clone() {
        SQLServerObjectReferenceExpr x = new SQLServerObjectReferenceExpr();

        x.server = server;
        x.database = database;
        x.schema = schema;

        x.schemaHashCode64 = schemaHashCode64;
        x.hashCode64 = hashCode64;

        return x;
    }

    /** 根据输入计算 64 位哈希，可供后续标识比较使用。 */
    public long nameHashCode64() {
        if (schemaHashCode64 == 0
                && schema != null) {
            schemaHashCode64 = FnvHash.hashCode64(schema);
        }
        return schemaHashCode64;
    }

    @Override
    public long hashCode64() {
        if (hashCode64 == 0) {
            if (server == null) {
                hashCode64 = new SQLPropertyExpr(
                        new SQLPropertyExpr(server, database),
                        schema
                ).hashCode64();
            } else {
                hashCode64 = new SQLPropertyExpr(database, schema)
                        .hashCode64();
            }
        }
        return hashCode64;
    }

    @Override
    public SQLColumnDefinition getResolvedColumn() {
        return null;
    }

    /** 按当前节点支持的结构返回子项，以便遍历者逐项处理。 */
    public List<SQLObject> getChildren() {
        return Collections.<SQLObject>emptyList();
    }
}
