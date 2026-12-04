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
package com.alibaba.druid.pool.vendor;

import com.alibaba.druid.pool.ExceptionSorter;

import java.sql.SQLException;
import java.sql.SQLRecoverableException;
import java.util.Properties;

/** 实现 PG 的 JDBC 异常分类，判断异常是否足以将连接标记为不可继续使用。 */
public class PGExceptionSorter implements ExceptionSorter {
    /** 根据 SQLState 识别 PG 的致命连接异常，判断结果供池决定是否继续复用连接。 */
    @Override
    public boolean isExceptionFatal(SQLException e) {
        if (e instanceof SQLRecoverableException) {
            return true;
        }

        String sqlState = e.getSQLState();
        if (sqlState == null) {
            return false;
        }

        // org.postgresql.util.PSQLState
        if (sqlState.startsWith("08")) {
            return true;
        }

        return false;
    }

    @Override
    public void configFromProperties(Properties properties) {
    }

}
