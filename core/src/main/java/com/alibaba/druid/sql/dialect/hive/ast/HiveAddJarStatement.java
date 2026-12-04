package com.alibaba.druid.sql.dialect.hive.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.dialect.hive.visitor.HiveASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** hive 方言的 ADD JAR 语句节点，保存 path。 */
public class HiveAddJarStatement extends SQLStatementImpl {
    public HiveAddJarStatement() {
        this.dbType = DbType.hive;
    }

    private String path;

    /** 读取 HiveAddJarStatement 保存的 path 字符串。 */
    public String getPath() {
        return path;
    }

    /** 将 path 文本保存在当前语法节点上，供访问该节点时读取。 */
    public void setPath(String path) {
        this.path = path;
    }

    /** 将通用访问器分派到 HiveASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof HiveASTVisitor) {
            accept0((HiveASTVisitor) visitor);
        }
    }

    /** 将当前 HiveAddJarStatement 交给 HiveASTVisitor，最后回调 endVisit。 */
    protected void accept0(HiveASTVisitor v) {
        v.visit(this);
        v.endVisit(this);
    }
}
