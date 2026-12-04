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
package com.alibaba.druid.util;

import javax.security.auth.callback.PasswordCallback;

import java.util.Properties;

public class DruidPasswordCallback extends PasswordCallback {
    private static final long serialVersionUID = 1L;

    private String url;

    private Properties properties;

    /** 以 "druidDataSource password", false 委托给同类构造入口，复用其初始化逻辑。 */
    public DruidPasswordCallback() {
        this("druidDataSource password", false);
    }

    /** 通过父类构造入口传递 prompt, echoOn。 */
    public DruidPasswordCallback(String prompt, boolean echoOn) {
        super(prompt, echoOn);
    }

    /** 读取连接地址，结果来自当前对象的 url 字段。 */
    public String getUrl() {
        return url;
    }

    /** 更新连接地址，后续读取使用当前字段 url。 */
    public void setUrl(String url) {
        this.url = url;
    }

    /** 向调用方提供当前对象持有的 Properties，底层引用保存在 properties。 */
    public Properties getProperties() {
        return properties;
    }

    /** 用传入的 Properties 替换当前 Properties 属性引用。 */
    public void setProperties(Properties properties) {
        this.properties = properties;
    }

}
