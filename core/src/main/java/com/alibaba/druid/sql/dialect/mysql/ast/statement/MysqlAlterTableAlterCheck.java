package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.statement.SQLAlterTableItem;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObjectImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 ALTER TABLE ALTER CHECK 语法节点，保存名称节点、enforced。 */
public class MysqlAlterTableAlterCheck extends MySqlObjectImpl implements SQLAlterTableItem {
    private SQLName name;
    private Boolean enforced;

    /** 将当前 MysqlAlterTableAlterCheck 交给 MySqlASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (getName() != null) {
                getName().accept(visitor);
            }
        }
        visitor.endVisit(this);
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 把传入的 SQLName 直接保存为名称节点。 */
    public void setName(SQLName name) {
        this.name = name;
    }

    /** 读取 MysqlAlterTableAlterCheck 上保存的 enforced 标志。 */
    public Boolean getEnforced() {
        return enforced;
    }

    /** 将 enforced 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setEnforced(Boolean enforced) {
        this.enforced = enforced;
    }
}
