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

import java.sql.RowId;

/** 为测试或演示提供 MockRowId，使上层可以在可控的 JDBC 调用环境中运行。对象持有 bytes。 */
public class MockRowId implements RowId {
    private byte[] bytes;

    public MockRowId() {
    }

    /** 初始化 MockRowId，保存 bytes。 */
    public MockRowId(byte[] bytes) {
        this.bytes = bytes;
    }

    /** 返回内部 bytes 数组的引用，读取时沿用当前数组的元素顺序。 */
    @Override
    public byte[] getBytes() {
        return bytes;
    }

    /** 更新 bytes，同一字段也在 MockRowId 中使用。 */
    public void setBytes(byte[] bytes) {
        this.bytes = bytes;
    }

}
