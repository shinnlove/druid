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
package com.alibaba.druid.stat;

/** 携带调用方附加的 SQL 名称、文件或逻辑 SQL 文本，StatFilter 在建立统计项时读取当前上下文。 */
public class JdbcStatContext {
    private String name;
    private String file;
    private String sql;
    private String requestId;

    private boolean traceEnable;

    public JdbcStatContext() {
    }

    /** 读取 traceEnable 开关，结果来自当前对象的 traceEnable 字段。 */
    public boolean isTraceEnable() {
        return traceEnable;
    }

    /** 更新 traceEnable 开关，后续读取使用当前字段 traceEnable。 */
    public void setTraceEnable(boolean traceEnable) {
        this.traceEnable = traceEnable;
    }

    /** 读取 JdbcStatContext 保存的 requestId 字符串。 */
    public String getRequestId() {
        return requestId;
    }

    /** 将 requestId 文本写入当前 JdbcStatContext 实例。 */
    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }

    /** 读取名称节点，结果来自当前对象的 name 字段。 */
    public String getName() {
        return name;
    }

    /** 更新名称节点，后续读取使用当前字段 name。 */
    public void setName(String name) {
        this.name = name;
    }

    public String getFile() {
        return file;
    }

    /** 将 file 文本写入当前 JdbcStatContext 实例。 */
    public void setFile(String file) {
        this.file = file;
    }

    /** 读取 SQL 文本，结果来自当前对象的 sql 字段。 */
    public String getSql() {
        return sql;
    }

    /** 更新 SQL 文本，后续读取使用当前字段 sql。 */
    public void setSql(String sql) {
        this.sql = sql;
    }

}
