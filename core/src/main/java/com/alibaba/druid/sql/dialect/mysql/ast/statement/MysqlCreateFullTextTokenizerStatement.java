package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.expr.SQLIdentifierExpr;
import com.alibaba.druid.sql.ast.expr.SQLTextLiteralExpr;
import com.alibaba.druid.sql.ast.expr.SQLValuableExpr;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;
import com.alibaba.druid.util.FnvHash;

import java.util.ArrayList;
import java.util.List;

/**
 * mysql 方言的 CREATE FULL TEXT TOKENIZER 语句节点，保存名称节点、typeName、userDefinedDict 等。
 *
 * @author lijun.cailj 2018/8/13
 */
public class MysqlCreateFullTextTokenizerStatement extends MySqlStatementImpl {
    private SQLName name;
    private SQLTextLiteralExpr typeName;
    private SQLTextLiteralExpr userDefinedDict;
    protected final List<SQLAssignItem> options = new ArrayList<SQLAssignItem>();

    /** 将当前 MysqlCreateFullTextTokenizerStatement 交给 MySqlASTVisitor。访问器要求继续时，依次访问名称节点、typeName、选项集合，最后回调 endVisit。 */
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, typeName);
            acceptChild(visitor, options);
        }
        visitor.endVisit(this);
    }

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 MysqlCreateFullTextTokenizerStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 取得 userDefinedDict 对应的 SQLTextLiteralExpr 子结构。 */
    public SQLTextLiteralExpr getUserDefinedDict() {
        return userDefinedDict;
    }

    /** 把传入的 SQLTextLiteralExpr 直接保存为 userDefinedDict。 */
    public void setUserDefinedDict(SQLTextLiteralExpr userDefinedDict) {
        this.userDefinedDict = userDefinedDict;
    }

    /** 取得 typeName 对应的 SQLTextLiteralExpr 子结构。 */
    public SQLTextLiteralExpr getTypeName() {
        return typeName;
    }

    /** 设置 typeName，并把传入子节点的父引用指向当前 MysqlCreateFullTextTokenizerStatement，使其能回溯所属语法结构。 */
    public void setTypeName(SQLTextLiteralExpr typeName) {
        if (name != null) {
            name.setParent(this);
        }
        this.typeName = typeName;
    }

    /** 返回对象持有的 options 集合，调用方取得的是同一个容器引用。 */
    public List<SQLAssignItem> getOptions() {
        return options;
    }

    /** 追加选项，并把传入子节点的父引用指向当前 MysqlCreateFullTextTokenizerStatement，使其能回溯所属语法结构。 */
    public void addOption(String name, SQLExpr value) {
        SQLAssignItem assignItem = new SQLAssignItem(new SQLIdentifierExpr(name), value);
        assignItem.setParent(this);
        options.add(assignItem);
    }

    /** 根据运行时类型分别处理 SQLIdentifierExpr，对应分支可在此方法中定位。 */
    public SQLExpr getOption(String name) {
        if (name == null) {
            return null;
        }

        long hash64 = FnvHash.hashCode64(name);

        for (SQLAssignItem item : options) {
            final SQLExpr target = item.getTarget();
            if (target instanceof SQLIdentifierExpr) {
                if (((SQLIdentifierExpr) target).hashCode64() == hash64) {
                    return item.getValue();
                }
            }
        }

        return null;
    }

    /** 按 SQLValuableExpr 等对象类型分派，相关处理可继续读 getOption。 */
    public Object getOptionValue(String name) {
        SQLExpr option = getOption(name);
        if (option instanceof SQLValuableExpr) {
            return ((SQLValuableExpr) option).getValue();
        }

        return null;
    }
}
