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
package com.alibaba.druid.wall.violation;

import com.alibaba.druid.wall.Violation;

public class SyntaxErrorViolation implements Violation {
    private final Exception exception;

    private final String sql;

    /** 初始化 SyntaxErrorViolation，保存 exception、SQL 文本。 */
    public SyntaxErrorViolation(Exception exception, String sql) {
        super();
        this.exception = exception;
        this.sql = sql;
    }

    /** 读取 SQL 文本，结果来自当前对象的 sql 字段。 */
    public String toString() {
        return this.sql;
    }

    /** 向调用方提供当前对象持有的 Exception，底层引用保存在 exception。 */
    public Exception getException() {
        return exception;
    }

    /** 读取 SQL 文本，结果来自当前对象的 sql 字段。 */
    public String getSql() {
        return sql;
    }

    public String getMessage() {
        if (exception == null) {
            return "syntax error";
        }

        return "syntax error: " + exception.getMessage();
    }

    /** 返回 ErrorCode.SYNTAX_ERROR 这一固定标识。 */
    @Override
    public int getErrorCode() {
        return ErrorCode.SYNTAX_ERROR;
    }
}
