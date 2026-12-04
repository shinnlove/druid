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
import com.alibaba.druid.sql.dialect.clickhouse.parser.CKStatementParser;
import com.alibaba.druid.sql.dialect.clickhouse.visitor.CKExportParameterVisitor;
import com.alibaba.druid.sql.parser.SQLParserFeature;
import com.alibaba.druid.sql.parser.SQLStatementParser;
import com.alibaba.druid.sql.visitor.ExportParameterVisitor;
import com.alibaba.druid.wall.WallConfig;
import com.alibaba.druid.wall.WallProvider;
import com.alibaba.druid.wall.WallVisitor;

/** 将 CK 方言的解析和访问规则接入 Wall 检查流程。 */
public class CKWallProvider extends WallProvider {
    public static final String DEFAULT_CONFIG_DIR = "META-INF/druid/wall/clickhouse";

    /** 以 new WallConfig(DEFAULT_CONFIG_DIR) 委托给同类构造入口，复用其初始化逻辑。 */
    public CKWallProvider() {
        this(new WallConfig(DEFAULT_CONFIG_DIR));
    }

    /** 构造时将 clickhouse 方言传给父类作为解析或输出上下文。 */
    public CKWallProvider(WallConfig config) {
        super(config, DbType.clickhouse);
    }

    /** 构造 SQLStatementParser 时会创建 CKStatementParser。 */
    @Override
    public SQLStatementParser createParser(String sql) {
        return new CKStatementParser(sql, SQLParserFeature.EnableSQLBinaryOpExprGroup);
    }

    /** 构造 WallVisitor 时会创建 ClickhouseWallVisitor。 */
    @Override
    public WallVisitor createWallVisitor() {
        return new ClickhouseWallVisitor(this);
    }

    /** 构造 ExportParameterVisitor 时会创建 CKExportParameterVisitor。 */
    @Override
    public ExportParameterVisitor createExportParameterVisitor() {
        return new CKExportParameterVisitor();
    }

}
