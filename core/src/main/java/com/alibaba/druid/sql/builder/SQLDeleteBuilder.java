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

/** 提供 SQLDeleteBuilder 的 SQL 构建能力。与 from、limit、where 等对照，可以看到支持的构建操作。 */
public interface SQLDeleteBuilder {
    SQLDeleteBuilder from(String table);

    SQLDeleteBuilder from(String table, String alias);

    SQLDeleteBuilder limit(int rowCount);

    SQLDeleteBuilder limit(int rowCount, int offset);

    SQLDeleteBuilder where(String sql);

    SQLDeleteBuilder whereAnd(String sql);

    SQLDeleteBuilder whereOr(String sql);
}
