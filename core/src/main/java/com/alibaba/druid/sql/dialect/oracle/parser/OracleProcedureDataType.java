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
package com.alibaba.druid.sql.dialect.oracle.parser;

import com.alibaba.druid.sql.ast.SQLDataTypeImpl;
import com.alibaba.druid.sql.ast.SQLParameter;
import com.alibaba.druid.sql.ast.SQLStatement;

import java.util.ArrayList;
import java.util.List;

public class OracleProcedureDataType extends SQLDataTypeImpl {
    private boolean isStatic;
    private final List<SQLParameter> parameters = new ArrayList<SQLParameter>();

    private SQLStatement block;

    /** 读取 OracleProcedureDataType 上保存的 isStatic 标志。 */
    public boolean isStatic() {
        return isStatic;
    }

    /** 将 isStatic 标志写入当前 OracleProcedureDataType 实例。 */
    public void setStatic(boolean aStatic) {
        isStatic = aStatic;
    }

    /** 返回对象持有的 parameters 集合，调用方取得的是同一个容器引用。 */
    public List<SQLParameter> getParameters() {
        return parameters;
    }

    /** 构造 OracleProcedureDataType 的副本，参数使用各自的 clone 复制。 */
    public OracleProcedureDataType clone() {
        OracleProcedureDataType x = new OracleProcedureDataType();
        cloneTo(x);

        x.isStatic = isStatic;
        for (SQLParameter parameter : parameters) {
            SQLParameter p2 = parameter.clone();
            p2.setParent(x);
            x.parameters.add(p2);
        }

        return x;
    }

    /** 向调用方提供当前对象持有的 SQLStatement，底层引用保存在 block。 */
    public SQLStatement getBlock() {
        return block;
    }

    /** 设置 block，并把传入子节点的父引用指向当前 OracleProcedureDataType，使其能回溯所属语法结构。 */
    public void setBlock(SQLStatement block) {
        if (block != null) {
            block.setParent(this);
        }
        this.block = block;
    }
}
