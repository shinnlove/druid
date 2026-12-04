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
package com.alibaba.druid.sql.ast.statement;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.SQLUtils;
import com.alibaba.druid.sql.ast.*;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;

import java.util.List;

/** 通用 SQL 的 CONSTRAINT 语法节点，保存数据库方言、名称节点、enable 等。 */
public abstract class SQLConstraintImpl extends SQLObjectImpl implements SQLConstraint, SQLDbTypedObject {
    protected DbType dbType;
    private SQLName name;
    protected Boolean enable;
    protected Boolean validate;
    protected Boolean rely;
    private SQLExpr comment;

    public List<SQLCommentHint> hints;

    public SQLConstraintImpl() {
    }

    /** 把当前节点选定的属性写入已有的目标节点，供 clone 路径复用。 */
    public void cloneTo(SQLConstraintImpl x) {
        if (getName() != null) {
            x.setName(getName().clone());
        }

        x.enable = enable;
        x.validate = validate;
        x.rely = rely;
    }

    /** 返回对象持有的 hints 集合，调用方取得的是同一个容器引用。 */
    public List<SQLCommentHint> getHints() {
        return hints;
    }

    /** 更新提示列表，后续读取使用当前字段 hints。 */
    public void setHints(List<SQLCommentHint> hints) {
        this.hints = hints;
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 SQLConstraintImpl，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 复用同名重载，实际传入 new SQLIdentifierExpr(name)。 */
    public void setName(String name) {
        this.setName(new SQLIdentifierExpr(name));
    }

    /** 读取 SQLConstraintImpl 上保存的 enable 标志。 */
    public Boolean getEnable() {
        return enable;
    }

    /** 将 enable 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setEnable(Boolean enable) {
        this.enable = enable;
    }

    /** 把当前节点选定的属性写入已有的目标节点，供 clone 路径复用。 */
    public void cloneTo(SQLConstraint x) {
        if (getName() != null) {
            x.setName(getName().clone());
        }
    }

    /** 读取 SQLConstraintImpl 上保存的 validate 标志。 */
    public Boolean getValidate() {
        return validate;
    }

    /** 将 validate 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setValidate(Boolean validate) {
        this.validate = validate;
    }

    /** 读取 SQLConstraintImpl 上保存的 rely 标志。 */
    public Boolean getRely() {
        return rely;
    }

    /** 将 rely 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setRely(Boolean rely) {
        this.rely = rely;
    }

    /** 读取数据库方言，结果来自当前对象的 dbType 字段。 */
    public DbType getDbType() {
        return dbType;
    }

    /** 更新数据库方言，后续读取使用当前字段 dbType。 */
    public void setDbType(DbType dbType) {
        this.dbType = dbType;
    }

    /** 取得注释对应的 SQLExpr 子结构。 */
    public SQLExpr getComment() {
        return comment;
    }

    /** 设置注释，并把传入子节点的父引用指向当前 SQLConstraintImpl，使其能回溯所属语法结构。 */
    public void setComment(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.comment = x;
    }

    /** 按 SQLIdentifierExpr 等对象类型分派，相关处理可继续读 setName。 */
    public void simplify() {
        if (getName() instanceof SQLIdentifierExpr) {
            SQLIdentifierExpr identExpr = (SQLIdentifierExpr) getName();
            String columnName = identExpr.getName();

            String normalized = SQLUtils.normalize(columnName, dbType);
            if (columnName != normalized) {
                this.setName(normalized);
            }
        }
    }

    /** 按原子节点引用定位可替换项，可更新名称节点、注释。 */
    public boolean replace(SQLExpr expr, SQLExpr target) {
        if (getName() == expr) {
            setName((SQLName) target);
            return true;
        }

        if (getComment() == expr) {
            setComment(target);
            return true;
        }
        return false;
    }
}
