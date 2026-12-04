package com.alibaba.druid.sql.dialect.hive.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLExprImpl;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** hive 方言的 INPUT OUTPUT FORMAT 语法节点，保存 input、output。 */
public class HiveInputOutputFormat extends SQLExprImpl {
    private SQLExpr input;
    private SQLExpr output;

    /** 比较节点时使用 input、output。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        HiveInputOutputFormat that = (HiveInputOutputFormat) o;

        if (input != null ? !input.equals(that.input) : that.input != null) {
            return false;
        }
        return output != null ? output.equals(that.output) : that.output == null;
    }

    /** 按 input、output 组合哈希值，供基于哈希的集合使用。 */
    @Override
    public int hashCode() {
        int result = input != null ? input.hashCode() : 0;
        result = 31 * result + (output != null ? output.hashCode() : 0);
        return result;
    }

    /** 将当前 HiveInputOutputFormat 交给 SQLASTVisitor。访问器要求继续时，依次访问 input、output，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        if (v.visit(this)) {
            acceptChild(v, input);
            acceptChild(v, output);
        }
        v.endVisit(this);
    }

    /** 构造 HiveInputOutputFormat 的副本，input、output 使用各自的 clone 复制。 */
    @Override
    public HiveInputOutputFormat clone() {
        HiveInputOutputFormat x = new HiveInputOutputFormat();

        if (input != null) {
            x.setInput(input.clone());
        }
        if (output != null) {
            x.setOutput(output.clone());
        }

        return x;
    }

    /** 取得 input 对应的 SQLExpr 子结构。 */
    public SQLExpr getInput() {
        return input;
    }

    /** 设置 input，并把传入子节点的父引用指向当前 HiveInputOutputFormat，使其能回溯所属语法结构。 */
    public void setInput(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.input = x;
    }

    /** 取得 output 对应的 SQLExpr 子结构。 */
    public SQLExpr getOutput() {
        return output;
    }

    /** 设置 output，并把传入子节点的父引用指向当前 HiveInputOutputFormat，使其能回溯所属语法结构。 */
    public void setOutput(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.output = x;
    }
}
