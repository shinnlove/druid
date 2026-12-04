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
package com.alibaba.druid.pool;

import com.alibaba.druid.support.logging.Log;

import java.util.Properties;

/**
 * 为数据源统计日志提供空适配器，log、配置与日志器设置可以由实际记录实现按需覆盖。
 *
 * @author wenshao [szujobs@hotmail.com]
 * @since 0.2.21
 */
public class DruidDataSourceStatLoggerAdapter implements DruidDataSourceStatLogger {
    /** 默认适配器为 log 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void log(DruidDataSourceStatValue statValue) {
    }

    /** 默认适配器为 configFromProperties 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void configFromProperties(Properties properties) {
    }

    /** 默认适配器为 setLogger 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void setLogger(Log logger) {
    }

    /** 默认适配器为 setLoggerName 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void setLoggerName(String loggerName) {
    }

}
