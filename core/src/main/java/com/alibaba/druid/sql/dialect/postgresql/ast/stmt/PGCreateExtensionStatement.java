package com.alibaba.druid.sql.dialect.postgresql.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.dialect.postgresql.visitor.PGASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** postgresql 方言的 CREATE EXTENSION 语句节点，保存名称节点、IF NOT EXISTS 标志、模式名等。 */
public class PGCreateExtensionStatement extends SQLStatementImpl implements PGSQLStatement {
    /** 构造时将 postgresql 方言传给父类作为解析或输出上下文。 */
    public PGCreateExtensionStatement() {
        super(DbType.postgresql);
    }

    private SQLName name;
    private boolean ifNotExists;
    private SQLName schema;
    private String version;
    private boolean cascade;

    /** 取得名称节点对应的 SQLName 子结构。 */
    public SQLName getName() {
        return name;
    }

    /** 设置名称节点，并把传入子节点的父引用指向当前 PGCreateExtensionStatement，使其能回溯所属语法结构。 */
    public void setName(SQLName name) {
        if (name != null) {
            name.setParent(this);
        }
        this.name = name;
    }

    /** 读取 IF NOT EXISTS 标志，结果来自当前对象的 ifNotExists 字段。 */
    public boolean isIfNotExists() {
        return ifNotExists;
    }

    /** 更新 IF NOT EXISTS 标志，后续读取使用当前字段 ifNotExists。 */
    public void setIfNotExists(boolean ifNotExists) {
        this.ifNotExists = ifNotExists;
    }

    /** 取得模式名对应的 SQLName 子结构。 */
    public SQLName getSchema() {
        return schema;
    }

    /** 设置模式名，并把传入子节点的父引用指向当前 PGCreateExtensionStatement，使其能回溯所属语法结构。 */
    public void setSchema(SQLName schema) {
        if (schema != null) {
            schema.setParent(this);
        }
        this.schema = schema;
    }

    /** 读取 PGCreateExtensionStatement 保存的 version 字符串。 */
    public String getVersion() {
        return version;
    }

    /** 将 version 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setVersion(String version) {
        this.version = version;
    }

    /** 读取级联标志，结果来自当前对象的 cascade 字段。 */
    public boolean isCascade() {
        return cascade;
    }

    /** 更新级联标志，后续读取使用当前字段 cascade。 */
    public void setCascade(boolean cascade) {
        this.cascade = cascade;
    }

    /** 将通用访问器分派到 PGASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof PGASTVisitor) {
            accept0((PGASTVisitor) visitor);
        }
    }

    /** 将当前 PGCreateExtensionStatement 交给 PGASTVisitor。访问器要求继续时，依次访问名称节点、模式名，最后回调 endVisit。 */
    @Override
    public void accept0(PGASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, schema);
        }
        visitor.endVisit(this);
    }
}
