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
package com.alibaba.druid.support.spring;

import org.springframework.beans.factory.FactoryBean;

import javax.management.MBeanServer;

import java.lang.management.ManagementFactory;

public class MBeanServerFactoryBean implements FactoryBean {
    /** 由 ManagementFactory.getPlatformMBeanServer 完成返回值计算。 */
    public Object getObject() throws Exception {
        return ManagementFactory.getPlatformMBeanServer();
    }

    /** 读取保存在 MBeanServer.class 的 Class&lt;?&gt; 值。 */
    public Class<?> getObjectType() {
        return MBeanServer.class;
    }

    public boolean isSingleton() {
        return true;
    }
}
