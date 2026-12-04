package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/**
 * mysql 方言的 SHOW STC 语句节点，保存 full、isHis。
 *
 * @author lijun.cailj 2017/11/16
 */
public class MysqlShowStcStatement extends MySqlStatementImpl implements MySqlShowStatement {
    private boolean full;
    private boolean isHis;

    /** 将当前 MysqlShowStcStatement 交给 MySqlASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 读取 MysqlShowStcStatement 上保存的 full 标志。 */
    public boolean isFull() {
        return full;
    }

    /** 将 full 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFull(boolean full) {
        this.full = full;
    }

    /** 读取 MysqlShowStcStatement 上保存的 isHis 标志。 */
    public boolean isHis() {
        return isHis;
    }

    /** 将 isHis 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setHis(boolean his) {
        isHis = his;
    }
}
