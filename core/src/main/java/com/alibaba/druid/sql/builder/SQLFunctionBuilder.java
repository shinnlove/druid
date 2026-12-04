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
import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.expr.SQLMethodInvokeExpr;

/**
 * 提供 SQLFunctionBuilder 的 SQL 构建能力。与 SQLFunctionBuilder、length、lower 等对照，可以看到支持的构建操作。
 *
 * Created by wenshao on 09/07/2017.
 */
public class SQLFunctionBuilder {
    private final DbType dbType;

    /** 初始化 SQLFunctionBuilder，保存数据库方言。 */
    public SQLFunctionBuilder(DbType dbType) {
        this.dbType = dbType;
    }

    // for character function
    /** 返回 SQLMethodInvokeExpr 实例，供调用方继续使用。 */
    public SQLMethodInvokeExpr length(SQLExpr expr) {
        return new SQLMethodInvokeExpr("length", null, expr);
    }

    /** 返回 SQLMethodInvokeExpr 实例，供调用方继续使用。 */
    public SQLMethodInvokeExpr lower(SQLExpr expr) {
        return new SQLMethodInvokeExpr("lower", null, expr);
    }

    /** 返回 SQLMethodInvokeExpr 实例，供调用方继续使用。 */
    public SQLMethodInvokeExpr upper(SQLExpr expr) {
        return new SQLMethodInvokeExpr("upper", null, expr);
    }

    /** 返回 SQLMethodInvokeExpr 实例，供调用方继续使用。 */
    public SQLMethodInvokeExpr substr(SQLExpr expr) {
        return new SQLMethodInvokeExpr("substr", null, expr);
    }

    /** 返回 SQLMethodInvokeExpr 实例，供调用方继续使用。 */
    public SQLMethodInvokeExpr ltrim(SQLExpr expr) {
        return new SQLMethodInvokeExpr("ltrim", null, expr);
    }

    /** 返回 SQLMethodInvokeExpr 实例，供调用方继续使用。 */
    public SQLMethodInvokeExpr rtrim(SQLExpr expr) {
        return new SQLMethodInvokeExpr("rtrim", null, expr);
    }

    /** 返回 SQLMethodInvokeExpr 实例，供调用方继续使用。 */
    public SQLMethodInvokeExpr trim(SQLExpr expr) {
        return new SQLMethodInvokeExpr("trim", null, expr);
    }

    /** 返回 SQLMethodInvokeExpr 实例，供调用方继续使用。 */
    public SQLMethodInvokeExpr ifnull(SQLExpr expr1, SQLExpr expr2) {
        switch (dbType) {
            case ads:
            case presto:
            case trino:
            case odps:
            case supersql:
                return new SQLMethodInvokeExpr("coalesce", null, expr1, expr2);
            case oracle:
                return new SQLMethodInvokeExpr("nvl", null, expr1, expr2);
            case sqlserver:
                return new SQLMethodInvokeExpr("isnull", null, expr1, expr2);
            default:
                return new SQLMethodInvokeExpr("ifnull", null, expr1, expr2);
        }
    }

    public static final SQLFunctionBuilder Oracle = new SQLFunctionBuilder(DbType.oracle);
}
