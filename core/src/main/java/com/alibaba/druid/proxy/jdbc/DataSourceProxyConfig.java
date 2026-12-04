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
package com.alibaba.druid.proxy.jdbc;

import com.alibaba.druid.filter.Filter;

import javax.security.auth.callback.NameCallback;
import javax.security.auth.callback.PasswordCallback;

import java.util.ArrayList;
import java.util.List;

/**
 * @author wenshao [szujobs@hotmail.com]
 */
public class DataSourceProxyConfig {
    private String rawUrl;
    private String url;
    private String rawDriverClassName;
    private String name;
    private boolean jmx;

    private PasswordCallback passwordCallback;
    private NameCallback userCallback;
    private final List<Filter> filters = new ArrayList<Filter>();

    public DataSourceProxyConfig() {
    }

    /** 读取 DataSourceProxyConfig 上保存的 jmx 标志。 */
    public boolean isJmxOption() {
        return jmx;
    }

    /** 将 jmx 标志写入当前 DataSourceProxyConfig 实例。 */
    public void setJmxOption(boolean jmx) {
        this.jmx = jmx;
    }

    /** 将传入配置转换为 Boolean.parseBoolean(jmx) 后写入 jmx。 */
    public void setJmxOption(String jmx) {
        this.jmx = Boolean.parseBoolean(jmx);
    }

    /** 向调用方提供当前对象持有的 PasswordCallback，底层引用保存在 passwordCallback。 */
    public PasswordCallback getPasswordCallback() {
        return passwordCallback;
    }

    /** 用传入的 PasswordCallback 替换当前 PasswordCallback 属性引用。 */
    public void setPasswordCallback(PasswordCallback passwordCallback) {
        this.passwordCallback = passwordCallback;
    }

    /** 向调用方提供当前对象持有的 NameCallback，底层引用保存在 userCallback。 */
    public NameCallback getUserCallback() {
        return userCallback;
    }

    /** 用传入的 NameCallback 替换当前 UserCallback 属性引用。 */
    public void setUserCallback(NameCallback userCallback) {
        this.userCallback = userCallback;
    }

    /** 读取名称节点，结果来自当前对象的 name 字段。 */
    public String getName() {
        return name;
    }

    /** 更新名称节点，后续读取使用当前字段 name。 */
    public void setName(String name) {
        this.name = name;
    }

    /** 返回对象持有的 filters 集合，调用方取得的是同一个容器引用。 */
    public List<Filter> getFilters() {
        return filters;
    }

    public String getRawUrl() {
        return rawUrl;
    }

    /** 将 rawUrl 文本写入当前 DataSourceProxyConfig 实例。 */
    public void setRawUrl(String rawUrl) {
        this.rawUrl = rawUrl;
    }

    /** 读取连接地址，结果来自当前对象的 url 字段。 */
    public String getUrl() {
        return url;
    }

    /** 更新连接地址，后续读取使用当前字段 url。 */
    public void setUrl(String url) {
        this.url = url;
    }

    /** 读取 DataSourceProxyConfig 保存的 rawDriverClassName 字符串。 */
    public String getRawDriverClassName() {
        return rawDriverClassName;
    }

    /** 将 rawDriverClassName 文本写入当前 DataSourceProxyConfig 实例。 */
    public void setRawDriverClassName(String driverClassName) {
        this.rawDriverClassName = driverClassName;
    }
}
