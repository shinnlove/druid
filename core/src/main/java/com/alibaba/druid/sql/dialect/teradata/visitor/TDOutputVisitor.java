package com.alibaba.druid.sql.dialect.teradata.visitor;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLDataType;
import com.alibaba.druid.sql.ast.SQLSetQuantifier;
import com.alibaba.druid.sql.ast.SQLTop;
import com.alibaba.druid.sql.ast.statement.SQLCreateTableStatement;
import com.alibaba.druid.sql.ast.statement.SQLPrimaryKeyImpl;
import com.alibaba.druid.sql.ast.statement.SQLSelectQueryBlock;
import com.alibaba.druid.sql.dialect.teradata.TeraData;
import com.alibaba.druid.sql.dialect.teradata.ast.TDCreateTableStatement;
import com.alibaba.druid.sql.dialect.teradata.ast.TDDateDataType;
import com.alibaba.druid.sql.dialect.teradata.ast.TDNormalize;
import com.alibaba.druid.sql.dialect.teradata.ast.TDSelectQueryBlock;
import com.alibaba.druid.sql.visitor.SQLASTOutputVisitor;

/** 将 teradata 方言语法树输出为 SQL。visit 重载按节点类型选取关键字、子句顺序和标点，调用方可以沿具体节点跟踪输出。 */
public class TDOutputVisitor extends SQLASTOutputVisitor implements TDASTVisitor {
    /** 构造时将 teradata 方言传给父类作为解析或输出上下文。 */
    public TDOutputVisitor(StringBuilder appender) {
        super(appender, DbType.teradata, TeraData.dialect);
    }

    /** 将 WITH DELETED ROWS、AS JSON 等 SQL 片段写入访问器的输出。 */
    protected void printSelectListBefore(SQLSelectQueryBlock x) {
        if (x instanceof TDSelectQueryBlock) {
            print(' ');
            TDSelectQueryBlock tdSelectQueryBlock = (TDSelectQueryBlock) x;
            if (tdSelectQueryBlock.isWithDeletedRows()) {
                print0(ucase ? "WITH DELETED ROWS " : " with deleted rows ");
            }
            if (tdSelectQueryBlock.isAsJson()) {
                print0(ucase ? "AS JSON " : " as json ");
            }
        }
    }
    /** 将 ALL、DISTINCT、NORMALIZE 等 SQL 片段写入访问器的输出。 */
    @Override
    public void printSqlSetQuantifier(SQLSelectQueryBlock x) {
        final int distinctOption = x.getDistionOption();
        if (SQLSetQuantifier.ALL == distinctOption) {
            print0(ucase ? "ALL " : "all ");
        } else if (SQLSetQuantifier.DISTINCT == distinctOption) {
            print0(ucase ? "DISTINCT " : "distinct ");
        } else if (x instanceof TDSelectQueryBlock && (((TDSelectQueryBlock) x).getNormalize() != null)) {
            TDNormalize normalize = ((TDSelectQueryBlock) x).getNormalize();
            print0(ucase ? "NORMALIZE " : "normalize ");
            if (normalize.isMeets() || normalize.isOverlaps()) {
                print0(ucase ? "ON " : "on ");
                if (normalize.isMeetsFirst()) {
                    print0(ucase ? "MEETS " : "meets ");
                } else {
                    print0(ucase ? "OVERLAPS " : "overlaps ");
                }
                if (normalize.isMeets() && normalize.isOverlaps()) {
                    print0(ucase ? "OR " : "or ");
                    if (!normalize.isMeetsFirst()) {
                        print0(ucase ? "MEETS " : "meets ");
                    } else {
                        print0(ucase ? "OVERLAPS " : "overlaps ");
                    }
                }
            }
        }
    }

    /** 按 TDSelectQueryBlock 等对象类型分派，相关处理可继续读 print、visit。 */
    @Override
    public void printTop(SQLSelectQueryBlock x) {
        if (x instanceof TDSelectQueryBlock) {
            SQLTop top = ((TDSelectQueryBlock) x).getTop();
            if (top != null) {
                print(' ');
                visit(top);
            }
        }
    }

    /** 输出 SQLDataType 的 SQL 片段。 */
    @Override
    public boolean visit(SQLDataType x) {
        super.visit(x);
        if (x instanceof TDDateDataType) {
            TDDateDataType dataType = (TDDateDataType) x;
            if (dataType.getFormat() != null) {
                print(ucase ? " FORMAT " : " format ");
                dataType.getFormat().accept(this);
            }
        }
        return false;
    }

    /** 将 ON COMMIT 等 SQL 片段写入访问器的输出。 */
    protected void printCreateTableRest(SQLCreateTableStatement x) {
        if (x instanceof TDCreateTableStatement) {
            TDCreateTableStatement stmt = (TDCreateTableStatement) x;
            if (stmt.getPrimaryKey() != null) {
                visit((SQLPrimaryKeyImpl) stmt.getPrimaryKey());
            }
            if (stmt.getOnCommitRows() != null) {
                print0(ucase ? "ON COMMIT " : "on commit ");
                print0(ucase ? stmt.getOnCommitRows().name().toUpperCase() : stmt.getOnCommitRows().name().toLowerCase());
                print0(ucase ? " ROWS" : " rows");
            }
        }
    }

    /** 输出 SQLPrimaryKeyImpl 的 SQL 片段，涉及列清单，此分支使用 PRIMARY INDEX 关键字。 */
    @Override
    public boolean visit(SQLPrimaryKeyImpl x) {
        println();
        print0(ucase ? "PRIMARY INDEX " : "primary index ");

        print('(');
        printAndAccept(x.getColumns(), ", ");
        print(')');
        println();
        return false;
    }
}
