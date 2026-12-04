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

import java.sql.ParameterMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** 为测试或演示提供 MockParameterMetaData，使上层可以在可控的 JDBC 调用环境中运行。对象持有 parameters。 */
public class MockParameterMetaData implements ParameterMetaData {
    public MockParameterMetaData() {
    }

    private final List<Parameter> parameters = new ArrayList<Parameter>();

    /** 返回对象持有的 parameters 集合，调用方取得的是同一个容器引用。 */
    public List<Parameter> getParameters() {
        return parameters;
    }

    @Override
    public <T> T unwrap(Class<T> iface) throws SQLException {
        return null;
    }

    /** 此实现对 isWrapperFor 固定返回 false，调用方据此选择相应的处理分支。 */
    @Override
    public boolean isWrapperFor(Class<?> iface) throws SQLException {
        return false;
    }

    /** 由 parameters.size 完成返回值计算。 */
    @Override
    public int getParameterCount() throws SQLException {
        return parameters.size();
    }

    /** 由 parameters.get 完成返回值计算。 */
    @Override
    public int isNullable(int param) throws SQLException {
        return parameters.get(param - 1).getNullable();
    }

    /** 由 parameters.get 完成返回值计算。 */
    @Override
    public boolean isSigned(int param) throws SQLException {
        return parameters.get(param - 1).isSigned();
    }

    /** 由 parameters.get 完成返回值计算。 */
    @Override
    public int getPrecision(int param) throws SQLException {
        return parameters.get(param - 1).getPrecision();
    }

    /** 由 parameters.get 完成返回值计算。 */
    @Override
    public int getScale(int param) throws SQLException {
        return parameters.get(param - 1).getScale();
    }

    /** 由 parameters.get 完成返回值计算。 */
    @Override
    public int getParameterType(int param) throws SQLException {
        return parameters.get(param - 1).getType();
    }

    /** 由 parameters.get 完成返回值计算。 */
    @Override
    public String getParameterTypeName(int param) throws SQLException {
        return parameters.get(param - 1).getTypeName();
    }

    /** 由 parameters.get 完成返回值计算。 */
    @Override
    public String getParameterClassName(int param) throws SQLException {
        return parameters.get(param - 1).getClassName();
    }

    /** 由 parameters.get 完成返回值计算。 */
    @Override
    public int getParameterMode(int param) throws SQLException {
        return parameters.get(param - 1).getMode();
    }

    /** 为测试或演示提供 Parameter，使上层可以在可控的 JDBC 调用环境中运行。对象持有 nullable、signed、mode 等。 */
    public static class Parameter {
        private int nullable;
        private boolean signed;
        private int mode;
        private String className;
        private int type;
        private String typeName;
        private int scale;
        private int precision;

        /** 读取类型标记，结果来自当前对象的 type 字段。 */
        public int getType() {
            return type;
        }

        /** 更新类型标记，后续读取使用当前字段 type。 */
        public void setType(int type) {
            this.type = type;
        }

        public int getNullable() {
            return nullable;
        }

        /** 将 nullable 数值写入当前 Parameter 实例。 */
        public void setNullable(int nullable) {
            this.nullable = nullable;
        }

        /** 读取 Parameter 上保存的 signed 标志。 */
        public boolean isSigned() {
            return signed;
        }

        /** 将 signed 标志写入当前 Parameter 实例。 */
        public void setSigned(boolean signed) {
            this.signed = signed;
        }

        /** 读取 Parameter 保存的 mode 数值。 */
        public int getMode() {
            return mode;
        }

        /** 将 mode 数值写入当前 Parameter 实例。 */
        public void setMode(int mode) {
            this.mode = mode;
        }

        /** 读取 Parameter 保存的 className 字符串。 */
        public String getClassName() {
            return className;
        }

        /** 将 className 文本写入当前 Parameter 实例。 */
        public void setClassName(String className) {
            this.className = className;
        }

        /** 读取 Parameter 保存的 typeName 字符串。 */
        public String getTypeName() {
            return typeName;
        }

        /** 将 typeName 文本写入当前 Parameter 实例。 */
        public void setTypeName(String typeName) {
            this.typeName = typeName;
        }

        /** 读取小数位数，结果来自当前对象的 scale 字段。 */
        public int getScale() {
            return scale;
        }

        /** 更新小数位数，后续读取使用当前字段 scale。 */
        public void setScale(int scale) {
            this.scale = scale;
        }

        /** 读取精度，结果来自当前对象的 precision 字段。 */
        public int getPrecision() {
            return precision;
        }

        /** 更新精度，后续读取使用当前字段 precision。 */
        public void setPrecision(int precision) {
            this.precision = precision;
        }

    }
}
