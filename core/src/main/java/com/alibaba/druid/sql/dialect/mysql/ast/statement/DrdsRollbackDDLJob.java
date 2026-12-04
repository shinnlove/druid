package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * mysql 方言的 ROLLBACK DDL JOB 语法节点，保存 jobIds。
 *
 * version 1.0
 * Author zzy
 * Date 2019-06-18 23:37
 */
public class DrdsRollbackDDLJob extends MySqlStatementImpl implements SQLStatement {
    private List<Long> jobIds = new ArrayList<Long>();

    /** 将当前 DrdsRollbackDDLJob 交给 MySqlASTVisitor，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 返回对象持有的 jobIds 集合，调用方取得的是同一个容器引用。 */
    public List<Long> getJobIds() {
        return jobIds;
    }

    /** 通过 jobIds.add 更新内部集合，本次使用 id。 */
    public void addJobId(long id) {
        jobIds.add(id);
    }
}
