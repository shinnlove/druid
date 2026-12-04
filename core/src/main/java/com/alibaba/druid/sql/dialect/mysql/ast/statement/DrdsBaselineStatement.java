package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.statement.SQLSelect;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/**
 * mysql 方言的 BASELINE 语句节点，保存 operation、baselineIds、查询节点。
 *
 * version 1.0
 * Author zzy
 * Date 2019/9/5 10:48
 */
public class DrdsBaselineStatement extends MySqlStatementImpl implements SQLStatement {
    private String operation;
    private List<Long> baselineIds = new ArrayList<Long>();

    private SQLSelect select;

    /** 将当前 DrdsBaselineStatement 交给 MySqlASTVisitor，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }

    public String getOperation() {
        return operation;
    }

    /** 将 operation 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setOperation(String operation) {
        this.operation = operation;
    }

    /** 通过 baselineIds.add 更新内部集合，本次使用 id。 */
    public void addBaselineId(long id) {
        baselineIds.add(id);
    }

    /** 返回对象持有的 baselineIds 集合，调用方取得的是同一个容器引用。 */
    public List<Long> getBaselineIds() {
        return baselineIds;
    }

    /** 取得查询节点对应的 SQLSelect 子结构。 */
    public SQLSelect getSelect() {
        return select;
    }

    /** 把传入的 SQLSelect 直接保存为查询节点。 */
    public void setSelect(SQLSelect select) {
        this.select = select;
    }

}
