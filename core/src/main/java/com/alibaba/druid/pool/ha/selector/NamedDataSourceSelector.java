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
package com.alibaba.druid.pool.ha.selector;

import com.alibaba.druid.pool.ha.HighAvailableDataSource;

import javax.sql.DataSource;

import java.util.Map;

/**
 * 在多数据源选择流程中提供 NamedDataSourceSelector。它维护 highAvailableDataSource、targetDataSourceName、defaultName。
 *
 * Use the given name in ThreadLocal variable to choose DataSource.
 *
 * @author DigitalSonic
 */
public class NamedDataSourceSelector implements DataSourceSelector {
    public static final String DEFAULT_NAME = "default";
    private HighAvailableDataSource highAvailableDataSource;
    private ThreadLocal<String> targetDataSourceName = new ThreadLocal<String>();
    private String defaultName = DEFAULT_NAME;

    /** 初始化 NamedDataSourceSelector，保存 highAvailableDataSource。 */
    public NamedDataSourceSelector(HighAvailableDataSource highAvailableDataSource) {
        this.highAvailableDataSource = highAvailableDataSource;
    }

    @Override
    public void init() {
    }

    @Override
    public void destroy() {
    }

    /** 由 DataSourceSelectorEnum.BY_NAME.getName 完成返回值计算。 */
    @Override
    public String getName() {
        return DataSourceSelectorEnum.BY_NAME.getName();
    }

    @Override
    public DataSource get() {
        if (highAvailableDataSource == null) {
            return null;
        }

        Map<String, DataSource> dataSourceMap = highAvailableDataSource.getAvailableDataSourceMap();
        if (dataSourceMap == null || dataSourceMap.isEmpty()) {
            return null;
        }
        if (dataSourceMap.size() == 1) {
            for (DataSource v : dataSourceMap.values()) {
                return v;
            }
        }
        String name = getTarget();
        if (name == null) {
            if (dataSourceMap.get(getDefaultName()) != null) {
                return dataSourceMap.get(getDefaultName());
            }
        } else {
            return dataSourceMap.get(name);
        }
        return null;
    }

    /** 由 targetDataSourceName.set 完成当前操作。 */
    @Override
    public void setTarget(String name) {
        targetDataSourceName.set(name);
    }

    /** 由 targetDataSourceName.get 完成返回值计算。 */
    public String getTarget() {
        return targetDataSourceName.get();
    }

    /** 通过 targetDataSourceName.remove 更新内部集合。 */
    public void resetDataSourceName() {
        targetDataSourceName.remove();
    }

    /** 读取 NamedDataSourceSelector 保存的 defaultName 字符串。 */
    public String getDefaultName() {
        return defaultName;
    }

    /** 将 defaultName 文本写入当前 NamedDataSourceSelector 实例。 */
    public void setDefaultName(String defaultName) {
        this.defaultName = defaultName;
    }
}
