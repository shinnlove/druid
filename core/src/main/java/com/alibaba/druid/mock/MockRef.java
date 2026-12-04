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
package com.alibaba.druid.mock;

import java.sql.Ref;
import java.sql.SQLException;
import java.util.Map;

/** 为测试或演示提供 MockRef，使上层可以在可控的 JDBC 调用环境中运行。对象持有 baseTypeName、object。 */
public class MockRef implements Ref {
    private String baseTypeName;
    private Object object;

    /** 将 baseTypeName 文本写入当前 MockRef 实例。 */
    public void setBaseTypeName(String baseTypeName) {
        this.baseTypeName = baseTypeName;
    }

    /** 读取 MockRef 保存的 baseTypeName 字符串。 */
    @Override
    public String getBaseTypeName() throws SQLException {
        return baseTypeName;
    }

    @Override
    public Object getObject(Map<String, Class<?>> map) throws SQLException {
        return object;
    }

    @Override
    public Object getObject() throws SQLException {
        return object;
    }

    /** 用传入的 Object 替换当前 Object 属性引用。 */
    @Override
    public void setObject(Object value) throws SQLException {
        this.object = value;
    }

}
