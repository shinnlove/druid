package com.alibaba.druid.sql.dialect.odps.ast;

import com.alibaba.druid.sql.ast.SQLDataType;
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.expr.SQLMethodInvokeExpr;
import com.alibaba.druid.sql.dialect.odps.visitor.OdpsASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** odps 方言的 NEW 表达式节点，保存 array、initValues、typeParameters。 */
public class OdpsNewExpr extends SQLMethodInvokeExpr implements OdpsObject {
    private boolean array;

    private List<SQLExpr> initValues = new ArrayList<>();
    private List<SQLDataType> typeParameters = new ArrayList<>();

    public OdpsNewExpr() {
    }

    /** 新建 OdpsNewExpr，交给 cloneTo 复制节点内容后返回。 */
    @Override
    public OdpsNewExpr clone() {
        OdpsNewExpr x = new OdpsNewExpr();
        cloneTo(x);
        return x;
    }

    /** 将通用访问器分派到 OdpsASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor v) {
        accept0((OdpsASTVisitor) v);
    }

    /** 将当前 OdpsNewExpr 交给 OdpsASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(OdpsASTVisitor visitor) {
        if (visitor.visit(this)) {
            if (this.owner != null) {
                this.owner.accept(visitor);
            }

            for (SQLExpr arg : this.arguments) {
                if (arg != null) {
                    arg.accept(visitor);
                }
            }

            if (this.from != null) {
                this.from.accept(visitor);
            }

            if (this.using != null) {
                this.using.accept(visitor);
            }

            if (this.hasFor != null) {
                this.hasFor.accept(visitor);
            }

            visitor.endVisit(this);
        }
        visitor.endVisit(this);
    }

    public void output(StringBuilder buf) {
        buf.append("new ");
        super.output(buf);
    }

    /** 读取 OdpsNewExpr 上保存的 array 标志。 */
    public boolean isArray() {
        return array;
    }

    /** 将 array 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setArray(boolean array) {
        this.array = array;
    }

    /** 返回对象持有的 initValues 集合，调用方取得的是同一个容器引用。 */
    public List<SQLExpr> getInitValues() {
        return initValues;
    }

    /** 返回对象持有的 typeParameters 集合，调用方取得的是同一个容器引用。 */
    public List<SQLDataType> getTypeParameters() {
        return typeParameters;
    }
}
