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

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLAlterStatement;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 ALTER TABLESPACE 语句节点，保存名称节点、addDataFile、dropDataFile 等。 */
public class MySqlAlterTablespaceStatement extends MySqlStatementImpl implements SQLAlterStatement {
    private SQLName name;

    private SQLExpr addDataFile;
    private SQLExpr dropDataFile;
    private SQLExpr initialSize;
    private boolean wait;
    private SQLExpr engine;

    /** 将当前 MySqlAlterTablespaceStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问名称节点、addDataFile、初始连接数、存储引擎，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, addDataFile);
            acceptChild(visitor, initialSize);
            acceptChild(visitor, engine);
        }
        visitor.endVisit(this);
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 MySqlAlterTablespaceStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 取得 addDataFile 对应的 SQLExpr 子结构。 */
    public SQLExpr getAddDataFile() {
        return addDataFile;
    }

    /** 设置 addDataFile，并把传入子节点的父引用指向当前 MySqlAlterTablespaceStatement，使其能回溯所属语法结构。 */
    public void setAddDataFile(SQLExpr addDataFile) {
        if (addDataFile != null) {
            addDataFile.setParent(this);
        }
        this.addDataFile = addDataFile;
    }

    /** 取得 dropDataFile 对应的 SQLExpr 子结构。 */
    public SQLExpr getDropDataFile() {
        return dropDataFile;
    }

    /** 设置 dropDataFile，并把传入子节点的父引用指向当前 MySqlAlterTablespaceStatement，使其能回溯所属语法结构。 */
    public void setDropDataFile(SQLExpr dropDataFile) {
        if (dropDataFile != null) {
            dropDataFile.setParent(this);
        }
        this.dropDataFile = dropDataFile;
    }

    /** 取得初始连接数对应的 SQLExpr 子结构。 */
    public SQLExpr getInitialSize() {
        return initialSize;
    }

    /** 设置初始连接数，并把传入子节点的父引用指向当前 MySqlAlterTablespaceStatement，使其能回溯所属语法结构。 */
    public void setInitialSize(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.initialSize = x;
    }

    /** 读取 MySqlAlterTablespaceStatement 上保存的 wait 标志。 */
    public boolean isWait() {
        return wait;
    }

    /** 将 wait 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWait(boolean wait) {
        this.wait = wait;
    }

    /** 取得存储引擎对应的 SQLExpr 子结构。 */
    public SQLExpr getEngine() {
        return engine;
    }

    /** 设置存储引擎，并把传入子节点的父引用指向当前 MySqlAlterTablespaceStatement，使其能回溯所属语法结构。 */
    public void setEngine(SQLExpr engine) {
        if (engine != null) {
            engine.setParent(this);
        }
        this.engine = engine;
    }
}
