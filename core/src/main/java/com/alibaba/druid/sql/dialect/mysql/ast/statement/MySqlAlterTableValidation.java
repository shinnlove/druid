package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.statement.SQLAlterTableItem;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObjectImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/**
 * mysql 方言的 ALTER TABLE VALIDATION 语法节点，保存 withValidation。
 *
 * version 1.0
 * Author zzy
 * Date 2019-06-03 16:22
 */
public class MySqlAlterTableValidation extends MySqlObjectImpl implements SQLAlterTableItem {
    private boolean withValidation;

    /** 将当前 MySqlAlterTableValidation 交给 MySqlASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 读取 MySqlAlterTableValidation 上保存的 withValidation 标志。 */
    public boolean isWithValidation() {
        return withValidation;
    }

    /** 将 withValidation 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setWithValidation(boolean withValidation) {
        this.withValidation = withValidation;
    }
}
