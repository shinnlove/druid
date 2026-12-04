package com.alibaba.druid.sql.dialect.impala.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLPartitionValue;

/** impala 方言的 SQL PARTITION VALUE 语法节点，保存 leftBound、rightBound、leftOperator 等。 */
public class ImpalaSQLPartitionValue extends SQLPartitionValue {
    private Integer leftBound;
    private Integer rightBound;
    private Operator leftOperator;
    private Operator rightOperator;

    public ImpalaSQLPartitionValue() {
        super();
    }
    /** 更新运算符，后续读取使用当前字段 operator。 */
    public void setOperator(Operator operator) {
        this.operator = operator;
    }

    public Integer getLeftBound() {
        return leftBound;
    }

    /** 将 leftBound 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setLeftBound(Integer leftBound) {
        this.leftBound = leftBound;
    }

    public Integer getRightBound() {
        return rightBound;
    }

    /** 将 rightBound 数值保存在当前语法节点上，供访问该节点时读取。 */
    public void setRightBound(Integer rightBound) {
        this.rightBound = rightBound;
    }

    public String constructPartitionName() {
        StringBuilder sb = new StringBuilder();
        sb.append("partition_").append(leftBound != null ? leftBound.toString() : "")
                .append("_").append(rightBound != null ? rightBound.toString() : "");
        return sb.toString();
    }

    /** 取得 leftOperator 的 Operator 表示，供解析后的节点读取使用。 */
    public Operator getLeftOperator() {
        return leftOperator;
    }

    /** 用传入的 Operator 替换当前 LeftOperator 属性引用。 */
    public void setLeftOperator(Operator leftOperator) {
        this.leftOperator = leftOperator;
    }

    /** 取得 rightOperator 的 Operator 表示，供解析后的节点读取使用。 */
    public Operator getRightOperator() {
        return rightOperator;
    }

    /** 用传入的 Operator 替换当前 RightOperator 属性引用。 */
    public void setRightOperator(Operator rightOperator) {
        this.rightOperator = rightOperator;
    }

    /** 构造 ImpalaSQLPartitionValue 的副本，将当前实现选择保留的内容带入返回节点。 */
    @Override
    public ImpalaSQLPartitionValue clone() {
        ImpalaSQLPartitionValue x = new ImpalaSQLPartitionValue();
        x.setOperator(operator);
        x.setLeftBound(leftBound);
        x.setRightBound(rightBound);
        x.setLeftOperator(leftOperator);
        x.setRightOperator(rightOperator);
        for (SQLExpr item : items) {
            SQLExpr item2 = item.clone();
            item2.setParent(x);
            x.items.add(item2);
        }
        return x;
    }
}
