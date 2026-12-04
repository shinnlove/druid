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
package com.alibaba.druid.wall;

import java.sql.SQLException;
import java.util.Set;

/** 暴露 WallFilter 的 JMX 管理契约。可从 getDbType、isLogViolation、setLogViolation 等查到具体可读属性或管理操作。 */
public interface WallFilterMBean {
    String getDbType();

    boolean isLogViolation();

    void setLogViolation(boolean logViolation);

    boolean isThrowException();

    void setThrowException(boolean throwException);

    boolean isInited();

    void clearProviderCache();

    Set<String> getProviderWhiteList();

    String check(String sql) throws SQLException;

    long getViolationCount();

    void resetViolationCount();

    void clearWhiteList();

    boolean checkValid(String sql);
}
