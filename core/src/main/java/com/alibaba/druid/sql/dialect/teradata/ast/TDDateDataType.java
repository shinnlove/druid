package com.alibaba.druid.sql.dialect.teradata.ast;

import com.alibaba.druid.sql.ast.SQLDataTypeImpl;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.dialect.teradata.visitor.TDASTVisitor;

/** teradata 方言的 TD DATE DATA TYPE 语法节点，保存 format。 */
public class TDDateDataType extends SQLDataTypeImpl implements TDObject {
    private SQLExpr format;

    /** 通过父类构造入口传递 name。 */
    public TDDateDataType(String name) {
        super(name);
    }

    /** 把传入的 SQLExpr 直接保存为 format。 */
    public void setFormat(SQLExpr expr) {
        format = expr;
    }

    /** 取得 format 对应的 SQLExpr 子结构。 */
    public SQLExpr getFormat() {
        return format;
    }
    /** 将当前 TDDateDataType 交给 TDASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(TDASTVisitor visitor) {
        if (visitor.visit(this)) {
            format.accept(visitor);
            visitor.endVisit(this);
        }
    }
}
