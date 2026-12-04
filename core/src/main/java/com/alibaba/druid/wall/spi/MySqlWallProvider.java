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
import com.alibaba.druid.sql.dialect.mysql.parser.MySqlStatementParser;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlExportParameterVisitor;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.SQLStatementParser;
import com.alibaba.druid.sql.visitor.ExportParameterVisitor;
import com.alibaba.druid.wall.WallConfig;
import com.alibaba.druid.wall.WallProvider;
import com.alibaba.druid.wall.WallVisitor;

/** 将 MySql 方言的解析和访问规则接入 Wall 检查流程。 */
public class MySqlWallProvider extends WallProvider {
    public static final String DEFAULT_CONFIG_DIR = "META-INF/druid/wall/mysql";

    /** 以 new WallConfig(DEFAULT_CONFIG_DIR) 委托给同类构造入口，复用其初始化逻辑。 */
    public MySqlWallProvider() {
        this(new WallConfig(DEFAULT_CONFIG_DIR));
    }

    /** 构造时将 mysql 方言传给父类作为解析或输出上下文。 */
    public MySqlWallProvider(WallConfig config) {
        super(config, DbType.mysql);
    }

    /** 构造 SQLStatementParser 时会创建 MySqlStatementParser。 */
    @Override
    public SQLStatementParser createParser(String sql) {
        return new MySqlStatementParser(
                sql,
                SQLParserFeature.EnableSQLBinaryOpExprGroup,
                SQLParserFeature.StrictForWall
        );
    }

    /** 构造 WallVisitor 时会创建 MySqlWallVisitor。 */
    @Override
    public WallVisitor createWallVisitor() {
        return new MySqlWallVisitor(this);
    }

    /** 构造 ExportParameterVisitor 时会创建 MySqlExportParameterVisitor。 */
    @Override
    public ExportParameterVisitor createExportParameterVisitor() {
        return new MySqlExportParameterVisitor();
    }

}
