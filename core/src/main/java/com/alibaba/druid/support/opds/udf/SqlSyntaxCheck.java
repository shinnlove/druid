package com.alibaba.druid.support.opds.udf;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.SQLStatement;
import com.alibaba.druid.sql.parser.ParserException;
import com.alibaba.druid.sql.parser.SQLParserUtils;
import com.alibaba.druid.sql.parser.SQLStatementParser;
import com.aliyun.odps.udf.UDF;

import java.util.List;

public class SqlSyntaxCheck extends UDF {
    /** 复用同名重载，实际传入 sql, null, false。 */
    public Boolean evaluate(String sql) {
        return evaluate(sql, null, false);
    }

    /** 复用同名重载，实际传入 sql, dbTypeName, false。 */
    public Boolean evaluate(String sql, String dbTypeName) {
        return evaluate(sql, dbTypeName, false);
    }

    /** 处理 ParserException 等异常路径，方法中显式抛出的异常包括 IllegalArgumentException。 */
    public Boolean evaluate(String sql, String dbTypeName, boolean throwError) {
        if (sql == null || sql.length() == 0) {
            return null;
        }

        DbType dbType = dbTypeName == null ? null : DbType.valueOf(dbTypeName);

        try {
            SQLStatementParser parser = SQLParserUtils.createSQLStatementParser(sql, dbType);
            List<SQLStatement> statementList = parser.parseStatementList();
            return true;
        } catch (ParserException ex) {
            if (throwError) {
                throw new IllegalArgumentException("error sql : \n" + sql, ex);
            }

            return false;
        }
    }
}
