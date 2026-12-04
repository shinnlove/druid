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
package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.expr.SQLCharExpr;
import com.alibaba.druid.sql.ast.expr.SQLIntegerExpr;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 MIGRATE 语句节点，保存模式名、shardNames、migrateType 等。 */
public class MySqlMigrateStatement extends MySqlStatementImpl {
    private SQLName schema;
    private SQLCharExpr shardNames;
    private SQLIntegerExpr migrateType;
    private SQLCharExpr fromInsId;
    private SQLCharExpr fromInsIp;
    private SQLIntegerExpr fromInsPort;
    private SQLCharExpr fromInsStatus;
    private SQLCharExpr toInsId;
    private SQLCharExpr toInsIp;
    private SQLIntegerExpr toInsPort;
    private SQLCharExpr toInsStatus;

    /** 将当前 MySqlMigrateStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问模式名、shardNames、migrateType、fromInsId 等，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, schema);
            acceptChild(visitor, shardNames);
            acceptChild(visitor, migrateType);
            acceptChild(visitor, fromInsId);
            acceptChild(visitor, fromInsIp);
            acceptChild(visitor, fromInsPort);
            acceptChild(visitor, fromInsStatus);
            acceptChild(visitor, toInsId);
            acceptChild(visitor, toInsIp);
            acceptChild(visitor, toInsPort);
            acceptChild(visitor, toInsStatus);
        }
        visitor.endVisit(this);
    }

    /** 取得模式名对应的 SQLName 子结构。 */
    public SQLName getSchema() {
        return schema;
    }

    /** 把传入的 SQLName 直接保存为模式名。 */
    public void setSchema(SQLName schema) {
        this.schema = schema;
    }

    /** 取得 shardNames 对应的 SQLCharExpr 子结构。 */
    public SQLCharExpr getShardNames() {
        return shardNames;
    }

    /** 把传入的 SQLCharExpr 直接保存为 shardNames。 */
    public void setShardNames(SQLCharExpr shardNames) {
        this.shardNames = shardNames;
    }

    /** 取得 migrateType 对应的 SQLIntegerExpr 子结构。 */
    public SQLIntegerExpr getMigrateType() {
        return migrateType;
    }

    /** 把传入的 SQLIntegerExpr 直接保存为 migrateType。 */
    public void setMigrateType(SQLIntegerExpr migrateType) {
        this.migrateType = migrateType;
    }

    /** 取得 fromInsId 对应的 SQLCharExpr 子结构。 */
    public SQLCharExpr getFromInsId() {
        return fromInsId;
    }

    /** 把传入的 SQLCharExpr 直接保存为 fromInsId。 */
    public void setFromInsId(SQLCharExpr fromInsId) {
        this.fromInsId = fromInsId;
    }

    /** 取得 fromInsIp 对应的 SQLCharExpr 子结构。 */
    public SQLCharExpr getFromInsIp() {
        return fromInsIp;
    }

    /** 把传入的 SQLCharExpr 直接保存为 fromInsIp。 */
    public void setFromInsIp(SQLCharExpr fromInsIp) {
        this.fromInsIp = fromInsIp;
    }

    /** 取得 fromInsPort 对应的 SQLIntegerExpr 子结构。 */
    public SQLIntegerExpr getFromInsPort() {
        return fromInsPort;
    }

    /** 把传入的 SQLIntegerExpr 直接保存为 fromInsPort。 */
    public void setFromInsPort(SQLIntegerExpr fromInsPort) {
        this.fromInsPort = fromInsPort;
    }

    /** 取得 fromInsStatus 对应的 SQLCharExpr 子结构。 */
    public SQLCharExpr getFromInsStatus() {
        return fromInsStatus;
    }

    /** 把传入的 SQLCharExpr 直接保存为 fromInsStatus。 */
    public void setFromInsStatus(SQLCharExpr fromInsStatus) {
        this.fromInsStatus = fromInsStatus;
    }

    /** 取得 toInsId 对应的 SQLCharExpr 子结构。 */
    public SQLCharExpr getToInsId() {
        return toInsId;
    }

    /** 把传入的 SQLCharExpr 直接保存为 toInsId。 */
    public void setToInsId(SQLCharExpr toInsId) {
        this.toInsId = toInsId;
    }

    /** 取得 toInsIp 对应的 SQLCharExpr 子结构。 */
    public SQLCharExpr getToInsIp() {
        return toInsIp;
    }

    /** 把传入的 SQLCharExpr 直接保存为 toInsIp。 */
    public void setToInsIp(SQLCharExpr toInsIp) {
        this.toInsIp = toInsIp;
    }

    /** 取得 toInsPort 对应的 SQLIntegerExpr 子结构。 */
    public SQLIntegerExpr getToInsPort() {
        return toInsPort;
    }

    /** 把传入的 SQLIntegerExpr 直接保存为 toInsPort。 */
    public void setToInsPort(SQLIntegerExpr toInsPort) {
        this.toInsPort = toInsPort;
    }

    /** 取得 toInsStatus 对应的 SQLCharExpr 子结构。 */
    public SQLCharExpr getToInsStatus() {
        return toInsStatus;
    }

    /** 把传入的 SQLCharExpr 直接保存为 toInsStatus。 */
    public void setToInsStatus(SQLCharExpr toInsStatus) {
        this.toInsStatus = toInsStatus;
    }
}
