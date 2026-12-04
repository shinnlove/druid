package com.alibaba.druid.sql.dialect.gaussdb.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLPartitionValue;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** gaussdb 方言的 PARTITION VALUE 语法节点，保存 spaceName、dataNode、起始位置等。 */
public class GaussDbPartitionValue extends SQLPartitionValue {
    private SQLExpr spaceName;
    private SQLExpr dataNode;
    private SQLExpr start;
    private SQLExpr end;
    private SQLExpr every;
    private boolean isDistribute;

    /** 初始化 GaussDbPartitionValue，保存运算符。 */
    public GaussDbPartitionValue(Operator operator) {
        super();
        this.operator = operator;
    }

    /** 设置 spaceName，并把传入子节点的父引用指向当前 GaussDbPartitionValue，使其能回溯所属语法结构。 */
    public void setSpaceName(SQLExpr spaceName) {
        if (spaceName != null) {
            spaceName.setParent(this);
        }
        this.spaceName = spaceName;
    }

    /** 取得 spaceName 对应的 SQLExpr 子结构。 */
    public SQLExpr getSpaceName() {
        return spaceName;
    }

    /** 设置 dataNodes，并把传入子节点的父引用指向当前 GaussDbPartitionValue，使其能回溯所属语法结构。 */
    public void setDataNodes(SQLExpr dataNode) {
        if (dataNode != null) {
            dataNode.setParent(this);
        }
        this.dataNode = dataNode;
    }

    /** 取得 dataNode 对应的 SQLExpr 子结构。 */
    public SQLExpr getDataNode() {
        return dataNode;
    }

    /** 设置起始位置，并把传入子节点的父引用指向当前 GaussDbPartitionValue，使其能回溯所属语法结构。 */
    public void setStart(SQLExpr start) {
        if (start != null) {
            start.setParent(this);
        }
        this.start = start;
    }

    /** 取得起始位置对应的 SQLExpr 子结构。 */
    public SQLExpr getStart() {
        return start;
    }

    /** 设置结束位置，并把传入子节点的父引用指向当前 GaussDbPartitionValue，使其能回溯所属语法结构。 */
    public void setEnd(SQLExpr end) {
        if (end != null) {
            end.setParent(this);
        }
        this.end = end;
    }

    /** 取得结束位置对应的 SQLExpr 子结构。 */
    public SQLExpr getEnd() {
        return end;
    }

    /** 设置 every，并把传入子节点的父引用指向当前 GaussDbPartitionValue，使其能回溯所属语法结构。 */
    public void setEvery(SQLExpr every) {
        if (every != null) {
            every.setParent(this);
        }
        this.every = every;
    }

    /** 取得 every 对应的 SQLExpr 子结构。 */
    public SQLExpr getEvery() {
        return every;
    }

    /** 将 isDistribute 标志保存在当前语法节点上，供访问该节点时读取。 */
    public void setDistribute(boolean isDistribute) {
        this.isDistribute = isDistribute;
    }

    /** 读取 GaussDbPartitionValue 上保存的 isDistribute 标志。 */
    public boolean getDistribute() {
        return isDistribute;
    }

    /** 将当前 GaussDbPartitionValue 交给 SQLASTVisitor。访问器要求继续时，依次访问起始位置、结束位置、every、spaceName 等，最后回调 endVisit。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, start);
            acceptChild(visitor, end);
            acceptChild(visitor, every);
            acceptChild(visitor, spaceName);
            acceptChild(visitor, dataNode);
            visitor.endVisit(this);
        }
    }
}
