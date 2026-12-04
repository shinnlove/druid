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
package com.alibaba.druid.sql.builder;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.builder.impl.SQLDeleteBuilderImpl;
import com.alibaba.druid.sql.builder.impl.SQLSelectBuilderImpl;
import com.alibaba.druid.sql.builder.impl.SQLUpdateBuilderImpl;

/**
 * 提供 SQLBuilderFactory 的 SQL 构建能力。与 createSelectSQLBuilder、createDeleteBuilder、createUpdateBuilder 对照，可以看到支持的构建操作。
 */
public class SQLBuilderFactory {
    /** 构造 SQLSelectBuilder 时会创建 SQLSelectBuilderImpl。 */
    public static SQLSelectBuilder createSelectSQLBuilder(DbType dbType) {
        return new SQLSelectBuilderImpl(dbType);
    }

    /** 构造 SQLSelectBuilder 时会创建 SQLSelectBuilderImpl。 */
    public static SQLSelectBuilder createSelectSQLBuilder(String sql, DbType dbType) {
        return new SQLSelectBuilderImpl(sql, dbType);
    }

    /** 构造 SQLDeleteBuilder 时会创建 SQLDeleteBuilderImpl。 */
    public static SQLDeleteBuilder createDeleteBuilder(DbType dbType) {
        return new SQLDeleteBuilderImpl(dbType);
    }

    /** 构造 SQLDeleteBuilder 时会创建 SQLDeleteBuilderImpl。 */
    public static SQLDeleteBuilder createDeleteBuilder(String sql, DbType dbType) {
        return new SQLDeleteBuilderImpl(sql, dbType);
    }

    /** 构造 SQLUpdateBuilder 时会创建 SQLUpdateBuilderImpl。 */
    public static SQLUpdateBuilder createUpdateBuilder(DbType dbType) {
        return new SQLUpdateBuilderImpl(dbType);
    }

    /** 构造 SQLUpdateBuilder 时会创建 SQLUpdateBuilderImpl。 */
    public static SQLUpdateBuilder createUpdateBuilder(String sql, DbType dbType) {
        return new SQLUpdateBuilderImpl(sql, dbType);
    }
}
