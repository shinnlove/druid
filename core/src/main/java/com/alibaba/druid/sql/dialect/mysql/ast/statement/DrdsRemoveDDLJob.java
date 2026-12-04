package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * mysql 方言的 REMOVE DDL JOB 语法节点，保存 allCompleted、allPending、jobIds。
 *
 * version 1.0
 * Author zzy
 * Date 2019-06-18 23:41
 */
public class DrdsRemoveDDLJob extends MySqlStatementImpl implements SQLStatement {
    private boolean allCompleted;
    private boolean allPending;
    private List<Long> jobIds = new ArrayList<Long>();

    /** 将当前 DrdsRemoveDDLJob 交给 MySqlASTVisitor，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 读取 DrdsRemoveDDLJob 上保存的 allCompleted 标志。 */
    public boolean isAllCompleted() {
        return allCompleted;
    }

    /** 将 allCompleted 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAllCompleted(boolean allCompleted) {
        this.allCompleted = allCompleted;
    }

    /** 读取 DrdsRemoveDDLJob 上保存的 allPending 标志。 */
    public boolean isAllPending() {
        return allPending;
    }

    /** 将 allPending 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAllPending(boolean allPending) {
        this.allPending = allPending;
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
