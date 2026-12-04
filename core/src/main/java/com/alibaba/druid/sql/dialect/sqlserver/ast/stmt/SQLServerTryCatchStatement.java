package com.alibaba.druid.sql.dialect.sqlserver.ast.stmt;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.ast.SQLStatementImpl;
import com.alibaba.druid.sql.dialect.sqlserver.ast.SQLServerStatement;
import com.alibaba.druid.sql.dialect.sqlserver.visitor.SQLServerASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** sqlserver 方言的 SERVER TRY CATCH 语句节点，保存 tryStatements、catchStatements。 */
public class SQLServerTryCatchStatement extends SQLStatementImpl implements SQLServerStatement {
    /** 构造时将 sqlserver 方言传给父类作为解析或输出上下文。 */
    public SQLServerTryCatchStatement() {
        super(DbType.sqlserver);
    }

    private final List<SQLStatement> tryStatements = new ArrayList<SQLStatement>();
    private final List<SQLStatement> catchStatements = new ArrayList<SQLStatement>();

    /** 返回对象持有的 tryStatements 集合，调用方取得的是同一个容器引用。 */
    public List<SQLStatement> getTryStatements() {
        return tryStatements;
    }

    /** 返回对象持有的 catchStatements 集合，调用方取得的是同一个容器引用。 */
    public List<SQLStatement> getCatchStatements() {
        return catchStatements;
    }

    /** 将通用访问器分派到 SQLServerASTVisitor 的重载，具体方言节点从该入口继续遍历。 */
    @Override
    public void accept0(SQLASTVisitor visitor) {
        if (visitor instanceof SQLServerASTVisitor) {
            accept0((SQLServerASTVisitor) visitor);
        }
    }

    /** 将当前 SQLServerTryCatchStatement 交给 SQLServerASTVisitor。访问器要求继续时，依次访问 tryStatements、catchStatements，最后回调 endVisit。 */
    @Override
    public void accept0(SQLServerASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, tryStatements);
            acceptChild(visitor, catchStatements);
        }
        visitor.endVisit(this);
    }
}
