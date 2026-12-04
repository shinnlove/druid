package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.Objects;

/** 通用 SQL 的 JSON VALUE 表达式节点，保存 json、path。 */
public class SQLJSONValueExpr extends SQLExprImpl {
    private SQLExpr json;
    private SQLExpr path;

    /** 取得 json 对应的 SQLExpr 子结构。 */
    public SQLExpr getJson() {
        return json;
    }

    /** 设置 json，并把传入子节点的父引用指向当前 SQLJSONValueExpr，使其能回溯所属语法结构。 */
    public void setJson(SQLExpr json) {
        if (json != null) {
            json.setParent(this);
        }
        this.json = json;
    }

    /** 取得 path 对应的 SQLExpr 子结构。 */
    public SQLExpr getPath() {
        return path;
    }

    /** 设置 path，并把传入子节点的父引用指向当前 SQLJSONValueExpr，使其能回溯所属语法结构。 */
    public void setPath(SQLExpr path) {
        if (path != null) {
            path.setParent(this);
        }
        this.path = path;
    }

    /** 比较节点时使用 json、path。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        SQLJSONValueExpr that = (SQLJSONValueExpr) o;
        return Objects.equals(json, that.json) && Objects.equals(path, that.path);
    }

    /** 按 json、path 组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((json == null) ? 0 : json.hashCode());
        result = prime * result + ((path == null) ? 0 : path.hashCode());
        return result;
    }

    @Override
    protected void accept0(SQLASTVisitor v) {
    }

    @Override
    public SQLExpr clone() {
        return null;
    }
}
