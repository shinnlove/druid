package com.alibaba.druid.sql.dialect.hive.stmt;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.statement.SQLCreateFunctionStatement;
import com.alibaba.druid.sql.ast.statement.SQLCreateStatement;
import com.alibaba.druid.sql.dialect.hive.visitor.HiveASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** hive 方言的 CREATE FUNCTION 语句节点，保存 declare、className、location 等。 */
public class HiveCreateFunctionStatement extends SQLCreateFunctionStatement implements SQLCreateStatement {
    protected boolean declare;
    protected SQLExpr className;
    protected SQLExpr location;
    protected SQLExpr symbol;
    protected ResourceType resourceType;
    protected String code;

    public HiveCreateFunctionStatement() {
    }

    /** 将通用访问器分派到 HiveASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    public void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof HiveASTVisitor) {
            accept0((HiveASTVisitor) visitor);
        } else {
            super.accept0(visitor);
        }
    }

    /** 将当前 HiveCreateFunctionStatement 交给 HiveASTVisitor。访问器要求继续时，依次访问名称节点、className、location、symbol，最后回调 endVisit。 */
    protected void accept0(HiveASTVisitor visitor) {
        if (visitor.visit(this)) {
            this.acceptChild(visitor, name);
            this.acceptChild(visitor, className);
            this.acceptChild(visitor, location);
            this.acceptChild(visitor, symbol);
        }
        visitor.endVisit(this);
    }

    /** 向调用方提供当前对象持有的 SQLExpr，底层引用保存在 className。 */
    public SQLExpr getClassName() {
        return className;
    }

    /** 设置 className，并把传入子节点的父引用指向当前 HiveCreateFunctionStatement，使其能回溯所属语法结构。 */
    public void setClassName(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.className = x;
    }

    /** 向调用方提供当前对象持有的 SQLExpr，底层引用保存在 location。 */
    public SQLExpr getLocation() {
        return location;
    }

    /** 设置 location，并把传入子节点的父引用指向当前 HiveCreateFunctionStatement，使其能回溯所属语法结构。 */
    public void setLocation(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.location = x;
    }

    /** 向调用方提供当前对象持有的 SQLExpr，底层引用保存在 symbol。 */
    public SQLExpr getSymbol() {
        return symbol;
    }

    /** 设置 symbol，并把传入子节点的父引用指向当前 HiveCreateFunctionStatement，使其能回溯所属语法结构。 */
    public void setSymbol(SQLExpr x) {
        if (x != null) {
            x.setParent(this);
        }
        this.symbol = x;
    }

    /** 向调用方提供当前对象持有的 ResourceType，底层引用保存在 resourceType。 */
    public ResourceType getResourceType() {
        return resourceType;
    }

    /** 用传入的 ResourceType 替换当前 ResourceType 属性引用。 */
    public void setResourceType(ResourceType resourceType) {
        this.resourceType = resourceType;
    }

    /** 读取 HiveCreateFunctionStatement 保存的 code 字符串。 */
    public String getCode() {
        return code;
    }

    /** 将 code 文本写入当前 HiveCreateFunctionStatement 实例。 */
    public void setCode(String code) {
        this.code = code;
    }

    /** 读取 HiveCreateFunctionStatement 上保存的 declare 标志。 */
    public boolean isDeclare() {
        return declare;
    }

    /** 将 declare 标志写入当前 HiveCreateFunctionStatement 实例。 */
    public void setDeclare(boolean declare) {
        this.declare = declare;
    }

    /** 列举 hive 方言节点的 ResourceType 取值，包括 JAR、FILE、ARCHIVE 等。 */
    public static enum ResourceType {
        JAR, FILE, ARCHIVE, CODE
    }
}
