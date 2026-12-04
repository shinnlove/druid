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
package com.alibaba.druid.wall;

import java.util.Properties;

public abstract class WallProviderStatLoggerAdapter implements WallProviderStatLogger {
    /** 默认适配器为 WallProviderStatLoggerAdapter 保留空实现，扩展只需覆盖关心的回调。 */
    public WallProviderStatLoggerAdapter() {
    }

    /** 默认适配器为 log 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void log(WallProviderStatValue statValue) {
    }

    /** 默认适配器为 configFromProperties 保留空实现，扩展只需覆盖关心的回调。 */
    @Override
    public void configFromProperties(Properties properties) {
    }
}
