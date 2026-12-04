package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * mysql 方言的 CHANGE DDL JOB 语法节点，保存 jobId、skip、add 等。
 *
 * version 1.0
 * Author zzy
 * Date 2019-07-22 17:01
 */
public class DrdsChangeDDLJob extends MySqlStatementImpl implements SQLStatement {
    private long jobId;
    private boolean skip;
    private boolean add;
    private List<String> groupAndTableNameList = new ArrayList<String>();

    /** 将当前 DrdsChangeDDLJob 交给 MySqlASTVisitor，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    /** 读取 DrdsChangeDDLJob 保存的 jobId 数值。 */
    public long getJobId() {
        return jobId;
    }

    /** 将 jobId 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setJobId(long jobId) {
        this.jobId = jobId;
    }

    /** 读取 DrdsChangeDDLJob 上保存的 skip 标志。 */
    public boolean isSkip() {
        return skip;
    }

    /** 将 skip 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setSkip(boolean skip) {
        this.skip = skip;
    }

    /** 读取 DrdsChangeDDLJob 上保存的 add 标志。 */
    public boolean isAdd() {
        return add;
    }

    /** 将 add 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setAdd(boolean add) {
        this.add = add;
    }

    /** 返回对象持有的 groupAndTableNameList 集合，调用方取得的是同一个容器引用。 */
    public List<String> getGroupAndTableNameList() {
        return groupAndTableNameList;
    }

    /** 通过 this.groupAndTableNameList.add 更新内部集合，本次使用 groupAndTableName。 */
    public void addGroupAndTableNameList(String groupAndTableName) {
        this.groupAndTableNameList.add(groupAndTableName);
    }

}
