package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Objects;

/** 通用 SQL 的 CURRENT TIME 表达式节点，保存类型标记、timeZone。 */
public class SQLCurrentTimeExpr extends SQLExprImpl {
    private final Type type;
    private String timeZone;

    /** 初始化 SQLCurrentTimeExpr，保存类型标记。 */
    public SQLCurrentTimeExpr(Type type) {
        if (type == null) {
            throw new NullPointerException();
        }

        this.type = type;
    }

    /** 将当前 SQLCurrentTimeExpr 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        v.visit(this);
        v.endVisit(this);
    }

    /** 读取类型标记，结果来自当前对象的 type 字段。 */
    public Type getType() {
        return type;
    }

    /** 读取 SQLCurrentTimeExpr 保存的 timeZone 字符串。 */
    public String getTimeZone() {
        return timeZone;
    }

    /** 将 timeZone 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setTimeZone(String timeZone) {
        this.timeZone = timeZone;
    }

    /** 比较节点时使用类型标记、timeZone。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        SQLCurrentTimeExpr that = (SQLCurrentTimeExpr) o;

        if (type != that.type) {
            return false;
        }
        return Objects.equals(timeZone, that.timeZone);
    }

    /** 按类型标记、timeZone 组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = type.hashCode();
        result = 31 * result + (timeZone != null ? timeZone.hashCode() : 0);
        return result;
    }

    /** 构造 SQLCurrentTimeExpr 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLCurrentTimeExpr clone() {
        SQLCurrentTimeExpr x = new SQLCurrentTimeExpr(type);
        x.setTimeZone(timeZone);
        return x;
    }

    /** 列举通用 SQL 节点的 Type 取值，包括 CURRENT_TIME、CURRENT_DATE、CURDATE 等。 */
    public static enum Type {
        CURRENT_TIME("CURRENT_TIME"),
        CURRENT_DATE("CURRENT_DATE"),
        CURDATE("CURDATE"),
        CURTIME("CURTIME"),
        CURRENT_TIMESTAMP("CURRENT_TIMESTAMP"),
        LOCALTIME("LOCALTIME"),
        LOCALTIMESTAMP("LOCALTIMESTAMP"),
        SYSDATE("SYSDATE");

        public final String name;
        public final String nameLCase;

        /** 初始化 Type，保存名称节点。 */
        Type(String name) {
            this.name = name;
            this.nameLCase = name.toLowerCase();
        }
    }
}
