package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** 通用 SQL 的 RESET 语句节点，保存选项集合。 */
public class SQLResetStatement extends SQLStatementImpl {
    private List<String> options = new ArrayList<String>();

    /** 返回对象持有的 options 集合，调用方取得的是同一个容器引用。 */
    public List<String> getOptions() {
        return options;
    }

    /** 更新选项集合，后续读取使用当前字段 options。 */
    public void setOptions(List<String> options) {
        this.options = options;
    }

    /** 将当前 SQLResetStatement 交给 SQLASTVisitor，最后回调 endVisit。 */
    public void accept0(SQLASTVisitor visitor) {
        visitor.visit(this);
        visitor.endVisit(this);
    }
}
