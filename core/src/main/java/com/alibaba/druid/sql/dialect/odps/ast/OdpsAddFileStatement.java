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
package com.alibaba.druid.sql.dialect.odps.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLAlterStatement;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;

/** odps 方言的 ADD FILE 语句节点，保存类型标记、file、别名等。 */
public class OdpsAddFileStatement extends OdpsStatementImpl implements SQLAlterStatement {
    private FileType type = FileType.FILE;

    private String file;
    private String alias;

    protected SQLExpr comment;
    protected boolean force;

    public OdpsAddFileStatement() {
        super.dbType = DbType.odps;
    }

    /** 将当前 OdpsAddFileStatement 交给 OdpsASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(OdpsASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 读取类型标记，结果来自当前对象的 type 字段。 */
    public FileType getType() {
        return type;
    }

    /** 更新类型标记，后续读取使用当前字段 type。 */
    public void setType(FileType type) {
        this.type = type;
    }

    public String getFile() {
        return file;
    }

    /** 将 file 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setFile(String file) {
        this.file = file;
    }

    /** 读取别名，结果来自当前对象的 alias 字段。 */
    public String getAlias() {
        return alias;
    }

    /** 更新别名，后续读取使用当前字段 alias。 */
    public void setAlias(String alias) {
        this.alias = alias;
    }

    /** 取得注释对应的 SQLExpr 子结构。 */
    public SQLExpr getComment() {
        return comment;
    }

    /** 设置注释，并把传入子节点的父引用指向当前 OdpsAddFileStatement，使其能回溯所属语法结构。 */
    public void setComment(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.comment = x;
    }

    /** 读取 OdpsAddFileStatement 上保存的 force 标志。 */
    public boolean isForce() {
        return force;
    }

    /** 将 force 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setForce(boolean force) {
        this.force = force;
    }

    /** 列举 odps 方言节点的 FileType 取值，包括 FILE、ARCHIVE、JAR 等。 */
    public static enum FileType {
        FILE, ARCHIVE, JAR, PY
    }
}
