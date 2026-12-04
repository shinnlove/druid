package com.alibaba.druid.sql.dialect.mysql.parser;

import com.alibaba.druid.sql.ast.statement.SQLInsertStatement;
import com.alibaba.druid.sql.dialect.mysql.ast.statement.MySqlInsertStatement;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.util.JdbcUtils;

import java.io.Closeable;
import java.io.IOException;
import java.io.Reader;

public class MySqlInsertReader implements Closeable {
    private final Reader in;

    private char[] buf = new char[1024];
    private int pos;
    private char ch;

    MySqlStatementParser parser;

    private MySqlInsertStatement statement;

    /** 初始化 MySqlInsertReader，保存 in。 */
    public MySqlInsertReader(Reader in) {
        this.in = in;

    }

    /** 解析 SQL 时处理当前语法分支，本分支构造 MySqlStatementParser。 */
    public MySqlInsertStatement parseStatement() throws IOException {
        in.read(buf);
        String text = new String(buf);
        parser = new MySqlStatementParser(text, SQLParserFeature.InsertReader);

        statement = (MySqlInsertStatement) parser.parseStatement();
        this.pos = parser.getLexer().pos() - 1;
        this.ch = buf[pos];

        return statement;
    }

    /** 读取语句对象，结果来自当前对象的 statement 字段。 */
    public MySqlInsertStatement getStatement() {
        return statement;
    }

    public SQLInsertStatement.ValuesClause readCaluse() {
        return null;
    }

    public boolean isEOF() {
        return false;
    }

    /** 由 JdbcUtils.close 完成当前操作。 */
    @Override
    public void close() {
        JdbcUtils.close(in);
    }
}
