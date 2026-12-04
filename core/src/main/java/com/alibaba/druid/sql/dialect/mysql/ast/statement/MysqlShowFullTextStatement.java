package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.dialect.mysql.ast.FullTextType;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 SHOW FULL TEXT 语句节点，保存类型标记。 */
public class MysqlShowFullTextStatement extends MySqlStatementImpl implements MySqlShowStatement {
    private FullTextType type;

    /** 读取类型标记，结果来自当前对象的 type 字段。 */
    public FullTextType getType() {
        return type;
    }

    /** 更新类型标记，后续读取使用当前字段 type。 */
    public void setType(FullTextType type) {
        this.type = type;
    }

    /** 将当前 MysqlShowFullTextStatement 交给 MySqlASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

}
