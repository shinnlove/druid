package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.statement.SQLShowStatement;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * mysql 方言的 SHOW DDL JOBS 语法节点，保存 full、jobIds。
 *
 * version 1.0
 * Author zzy
 * Date 2019-06-16 21:37
 */
public class DrdsShowDDLJobs extends MySqlStatementImpl implements SQLShowStatement {
    private boolean full;
    private List<Long> jobIds = new ArrayList<Long>();

    /** 将当前 DrdsShowDDLJobs 交给 MySqlASTVisitor，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 读取 DrdsShowDDLJobs 上保存的 full 标志。 */
    public boolean isFull() {
        return full;
    }

    /** 将 full 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setFull(boolean full) {
        this.full = full;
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
