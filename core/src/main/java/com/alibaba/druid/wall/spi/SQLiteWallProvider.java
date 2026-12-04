package com.alibaba.druid.wall.spi;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.sqlite.parser.SQLiteStatementParser;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.SQLStatementParser;
import com.alibaba.druid.sql.visitor.ExportParameterVisitor;
import com.alibaba.druid.sql.visitor.ExportParameterizedOutputVisitor;
import com.alibaba.druid.wall.WallConfig;
import com.alibaba.druid.wall.WallProvider;
import com.alibaba.druid.wall.WallVisitor;

/** 将 SQLite 方言的解析和访问规则接入 Wall 检查流程。 */
public class SQLiteWallProvider extends WallProvider {
    public static final String DEFAULT_CONFIG_DIR = "META-INF/druid/wall/sqlite";

    /** 以 new WallConfig(DEFAULT_CONFIG_DIR) 委托给同类构造入口，复用其初始化逻辑。 */
    public SQLiteWallProvider() {
        this(new WallConfig(DEFAULT_CONFIG_DIR));
    }

    /** 构造时将 sqlite 方言传给父类作为解析或输出上下文。 */
    public SQLiteWallProvider(WallConfig config) {
        super(config, DbType.sqlite);
    }

    /** 构造 SQLStatementParser 时会创建 SQLiteStatementParser。 */
    @Override
    public SQLStatementParser createParser(String sql) {
        return new SQLiteStatementParser(sql, SQLParserFeature.EnableSQLBinaryOpExprGroup);
    }

    /** 构造 WallVisitor 时会创建 SQLiteWallVisitor。 */
    @Override
    public WallVisitor createWallVisitor() {
        return new SQLiteWallVisitor(this);
    }

    /** 构造 ExportParameterVisitor 时会创建 ExportParameterizedOutputVisitor。 */
    @Override
    public ExportParameterVisitor createExportParameterVisitor() {
        return new ExportParameterizedOutputVisitor();
    }
}
