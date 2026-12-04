/*
 * Copyright 1999-2017 Alibaba Group Holding Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alibaba.druid.wall.spi;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.dialect.sqlserver.parser.SQLServerStatementParser;
import com.alibaba.druid.sql.dialect.sqlserver.visitor.MSSQLServerExportParameterVisitor;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.SQLStatementParser;
import com.alibaba.druid.sql.visitor.ExportParameterVisitor;
import com.alibaba.druid.wall.WallConfig;
import com.alibaba.druid.wall.WallProvider;
import com.alibaba.druid.wall.WallVisitor;

/**
 * 将 SQLServer 方言的解析和访问规则接入 Wall 检查流程。
 *
 * SQLServerProvider
 *
 * @author RaymondXiu
 * @version 1.0, 2012-3-17
 */
public class SQLServerWallProvider extends WallProvider {
    public static final String DEFAULT_CONFIG_DIR = "META-INF/druid/wall/sqlserver";

    /** 以 new WallConfig(DEFAULT_CONFIG_DIR) 委托给同类构造入口，复用其初始化逻辑。 */
    public SQLServerWallProvider() {
        this(new WallConfig(DEFAULT_CONFIG_DIR));
    }

    /** 构造时将 sqlserver 方言传给父类作为解析或输出上下文。 */
    public SQLServerWallProvider(WallConfig config) {
        super(config, DbType.sqlserver);
    }

    /** 构造 SQLStatementParser 时会创建 SQLServerStatementParser。 */
    @Override
    public SQLStatementParser createParser(String sql) {
        return new SQLServerStatementParser(sql, SQLParserFeature.EnableSQLBinaryOpExprGroup);
    }

    @Override
    public WallVisitor createWallVisitor() {
        return new com.alibaba.druid.wall.spi.SQLServerWallVisitor(this);
    }

    /** 构造 ExportParameterVisitor 时会创建 MSSQLServerExportParameterVisitor。 */
    @Override
    public ExportParameterVisitor createExportParameterVisitor() {
        return new MSSQLServerExportParameterVisitor();
    }
}
