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

import java.sql.Savepoint;

/** 为测试或演示提供 MockSavepoint，使上层可以在可控的 JDBC 调用环境中运行。对象持有 savepointId、savepointName。 */
public class MockSavepoint implements Savepoint {
    private int savepointId;
    private String savepointName;

    /** 读取 MockSavepoint 保存的 savepointId 数值。 */
    public int getSavepointId() {
        return savepointId;
    }

    /** 将 savepointId 数值写入当前 MockSavepoint 实例。 */
    public void setSavepointId(int savepointId) {
        this.savepointId = savepointId;
    }

    /** 读取 MockSavepoint 保存的 savepointName 字符串。 */
    public String getSavepointName() {
        return savepointName;
    }

    /** 将 savepointName 文本写入当前 MockSavepoint 实例。 */
    public void setSavepointName(String savepointName) {
        this.savepointName = savepointName;
    }

}
