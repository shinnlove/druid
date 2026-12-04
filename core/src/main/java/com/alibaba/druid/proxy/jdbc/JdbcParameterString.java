/*
 * Copyright 1999-2018 Alibaba Group Holding Ltd.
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
package com.alibaba.druid.proxy.jdbc;

import java.sql.Types;
import java.util.Calendar;

public final class JdbcParameterString implements JdbcParameter {
    private final String value;

    public static final JdbcParameterString empty = new JdbcParameterString("");

    /** 初始化 JdbcParameterString，保存值。 */
    public JdbcParameterString(String value) {
        this.value = value;
    }

    /** 读取值，结果来自当前对象的 value 字段。 */
    @Override
    public Object getValue() {
        return value;
    }

    @Override
    public long getLength() {
        return 0;
    }

    @Override
    public Calendar getCalendar() {
        return null;
    }

    /** 返回 Types.VARCHAR 这一固定标识。 */
    @Override
    public int getSqlType() {
        return Types.VARCHAR;
    }

}
