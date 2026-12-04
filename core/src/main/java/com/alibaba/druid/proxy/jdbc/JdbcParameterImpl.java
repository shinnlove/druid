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

import java.util.Calendar;

public final class JdbcParameterImpl implements JdbcParameter {
    private final int sqlType;
    private final Object value;
    private final long length;
    private final Calendar calendar;
    private final int scaleOrLength;

    /** 初始化 JdbcParameterImpl，保存 sqlType、值、长度等。 */
    public JdbcParameterImpl(int sqlType, Object value, long length, Calendar calendar, int scaleOrLength) {
        this.sqlType = sqlType;
        this.value = value;
        this.length = length;
        this.calendar = calendar;
        this.scaleOrLength = scaleOrLength;
    }

    /** 以 sqlType, value, -1, null, -1 委托给同类构造入口，复用其初始化逻辑。 */
    public JdbcParameterImpl(int sqlType, Object value, long length, Calendar calendar) {
        this(sqlType, value, -1, null, -1);
    }

    /** 以 sqlType, value, -1, null 委托给同类构造入口，复用其初始化逻辑。 */
    public JdbcParameterImpl(int sqlType, Object value) {
        this(sqlType, value, -1, null);
    }

    /** 以 sqlType, value, length, null 委托给同类构造入口，复用其初始化逻辑。 */
    public JdbcParameterImpl(int sqlType, Object value, long length) {
        this(sqlType, value, length, null);
    }

    /** 以 sqlType, value, -1, calendar 委托给同类构造入口，复用其初始化逻辑。 */
    public JdbcParameterImpl(int sqlType, Object value, Calendar calendar) {
        this(sqlType, value, -1, calendar);
    }

    /** 返回 scaleOrLength 字段，同一属性也由 JdbcParameterImpl 访问。 */
    public int getScaleOrLength() {
        return scaleOrLength;
    }

    /** 读取值，结果来自当前对象的 value 字段。 */
    public Object getValue() {
        return value;
    }

    /** 读取长度，结果来自当前对象的 length 字段。 */
    public long getLength() {
        return length;
    }

    /** 向调用方提供当前对象持有的 Calendar，底层引用保存在 calendar。 */
    public Calendar getCalendar() {
        return calendar;
    }

    /** 返回 sqlType 字段，同一属性也由 JdbcParameterImpl 访问。 */
    public int getSqlType() {
        return sqlType;
    }
}
