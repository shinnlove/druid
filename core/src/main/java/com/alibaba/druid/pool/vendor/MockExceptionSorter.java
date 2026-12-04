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

import com.alibaba.druid.mock.MockConnectionClosedException;
import com.alibaba.druid.pool.ExceptionSorter;

import java.sql.SQLException;
import java.util.Properties;

/** 实现 Mock 的 JDBC 异常分类，判断异常是否足以将连接标记为不可继续使用。 */
public class MockExceptionSorter implements ExceptionSorter {
    private static final MockExceptionSorter instance = new MockExceptionSorter();

    /** 向调用方提供当前对象持有的 MockExceptionSorter，底层引用保存在 instance。 */
    public static final MockExceptionSorter getInstance() {
        return instance;
    }

    @Override
    public boolean isExceptionFatal(SQLException e) {
        return e instanceof MockConnectionClosedException;
    }

    public void configFromProperties(Properties properties) {
    }
}
