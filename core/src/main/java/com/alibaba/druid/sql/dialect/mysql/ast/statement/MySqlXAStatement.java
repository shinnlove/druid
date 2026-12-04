package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.DruidRuntimeException;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 XA 语句节点，保存类型标记、id。 */
public class MySqlXAStatement extends MySqlStatementImpl {
    private XAType type;
    private SQLExpr id;

    /** 读取类型标记，结果来自当前对象的 type 字段。 */
    public XAType getType() {
        return type;
    }

    /** 更新类型标记，后续读取使用当前字段 type。 */
    public void setType(XAType type) {
        this.type = type;
    }

    /** 取得 id 对应的 SQLExpr 子结构。 */
    public SQLExpr getId() {
        return id;
    }

    /** 设置 id，并把传入子节点的父引用指向当前 MySqlXAStatement，使其能回溯所属语法结构。 */
    public void setId(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.id = x;
    }

    /** 将当前 MySqlXAStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问 id，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, id);
        }
        v.endVisit(this);
    }

    /** 列举 mysql 方言节点的 XAType 取值，包括 START、BEGIN、END 等。 */
    public enum XAType {
        START,
        BEGIN,
        END,
        PREPARE,
        COMMIT,
        ROLLBACK,
        RECOVER;

        public static XAType of(String typeStr) {
            if (typeStr == null || typeStr.isEmpty()) {
                return null;
            }

            switch (typeStr.toUpperCase()) {
                case "START":
                    return XAType.START;
                case "BEGIN":
                    return XAType.BEGIN;
                case "END":
                    return XAType.END;
                case "PREPARE":
                    return XAType.PREPARE;
                case "COMMIT":
                    return XAType.COMMIT;
                case "ROLLBACK":
                    return XAType.ROLLBACK;
                case "RECOVER":
                    return XAType.RECOVER;
                default:
                    throw new DruidRuntimeException("not support xa type " + typeStr);
            }
        }
    }
}
