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

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLAlterStatement;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 CREATE EVENT 语句节点，保存 definer、名称节点、IF NOT EXISTS 标志等。 */
public class MySqlCreateEventStatement extends MySqlStatementImpl implements SQLAlterStatement {
    private SQLName definer;
    private SQLName name;

    private boolean ifNotExists;

    private MySqlEventSchedule schedule;
    private boolean onCompletionPreserve;
    private SQLName renameTo;
    private Boolean enable;
    private boolean disableOnSlave;
    private SQLExpr comment;
    private SQLStatement eventBody;

    public MySqlCreateEventStatement() {
        setDbType(DbType.mysql);
    }

    /** 取得 definer 对应的 SQLName 子结构。 */
    public SQLName getDefiner() {
        return definer;
    }

    /** 设置 definer，并把传入子节点的父引用指向当前 MySqlCreateEventStatement，使其能回溯所属语法结构。 */
    public void setDefiner(SQLName definer) {
        if (definer != null) {
            definer.setParent(this);
        }
        this.definer = definer;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 MySqlCreateEventStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 取得 schedule 对应的 MySqlEventSchedule 子结构。 */
    public MySqlEventSchedule getSchedule() {
        return schedule;
    }

    /** 设置 schedule，并把传入子节点的父引用指向当前 MySqlCreateEventStatement，使其能回溯所属语法结构。 */
    public void setSchedule(MySqlEventSchedule schedule) {
        if (schedule != null) {
            schedule.setParent(this);
        }
        this.schedule = schedule;
    }

    /** 读取 MySqlCreateEventStatement 上保存的 onCompletionPreserve 标志。 */
    public boolean isOnCompletionPreserve() {
        return onCompletionPreserve;
    }

    /** 将 onCompletionPreserve 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setOnCompletionPreserve(boolean onCompletionPreserve) {
        this.onCompletionPreserve = onCompletionPreserve;
    }

    /** 取得 renameTo 对应的 SQLName 子结构。 */
    public SQLName getRenameTo() {
        return renameTo;
    }

    /** 设置 renameTo，并把传入子节点的父引用指向当前 MySqlCreateEventStatement，使其能回溯所属语法结构。 */
    public void setRenameTo(SQLName renameTo) {
        if (renameTo != null) {
            renameTo.setParent(this);
        }
        this.renameTo = renameTo;
    }

    /** 读取 MySqlCreateEventStatement 上保存的 enable 标志。 */
    public Boolean getEnable() {
        return enable;
    }

    /** 将 enable 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setEnable(Boolean enable) {
        this.enable = enable;
    }

    /** 读取 MySqlCreateEventStatement 上保存的 disableOnSlave 标志。 */
    public boolean isDisableOnSlave() {
        return disableOnSlave;
    }

    /** 将 disableOnSlave 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDisableOnSlave(boolean disableOnSlave) {
        this.disableOnSlave = disableOnSlave;
    }

    /** 取得注释对应的 SQLExpr 子结构。 */
    public SQLExpr getComment() {
        return comment;
    }

    /** 设置注释，并把传入子节点的父引用指向当前 MySqlCreateEventStatement，使其能回溯所属语法结构。 */
    public void setComment(SQLExpr comment) {
        if (comment != null) {
            comment.setParent(this);
        }
        this.comment = comment;
    }

    /** 取得 eventBody 对应的 SQLStatement 子结构。 */
    public SQLStatement getEventBody() {
        return eventBody;
    }

    /** 设置 eventBody，并把传入子节点的父引用指向当前 MySqlCreateEventStatement，使其能回溯所属语法结构。 */
    public void setEventBody(SQLStatement eventBody) {
        if (eventBody != null) {
            eventBody.setParent(this);
        }
        this.eventBody = eventBody;
    }

    /** 读取 IF NOT EXISTS 标志，结果来自当前对象的 ifNotExists 字段。 */
    public boolean isIfNotExists() {
        return ifNotExists;
    }

    /** 更新 IF NOT EXISTS 标志，后续读取使用当前字段 ifNotExists。 */
    public void setIfNotExists(boolean ifNotExists) {
        this.ifNotExists = ifNotExists;
    }

    /** 将当前 MySqlCreateEventStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 definer、名称节点、schedule、renameTo 等，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, definer);
            acceptChild(visitor, name);
            acceptChild(visitor, schedule);
            acceptChild(visitor, renameTo);
            acceptChild(visitor, comment);
            acceptChild(visitor, eventBody);
        }
        visitor.endVisit(this);
    }

}
