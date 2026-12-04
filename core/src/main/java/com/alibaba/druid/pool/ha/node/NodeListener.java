/*
 * Copyright 1999-2020 Alibaba Group Holding Ltd.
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
package com.alibaba.druid.pool.ha.node;

import com.alibaba.druid.DruidRuntimeException;
import com.alibaba.druid.support.logging.Log;
import com.alibaba.druid.support.logging.LogFactory;

import java.util.*;

/**
 * 在多数据源选择流程中提供 NodeListener。它维护 prefix、properties、lastUpdateTime 等。
 *
 * This abstract class defines a listener to monitor the change of DataSource nodes.
 *
 * @author DigitalSonic
 * @see Observable
 */
public abstract class NodeListener extends Observable {
    private static final Log LOG = LogFactory.getLog(NodeListener.class);

    private String prefix = "";
    private Properties properties = new Properties();
    private Date lastUpdateTime;
    private Observer observer;

    /**
     * The method implements the detail update logic.
     */
    public abstract List<NodeEvent> refresh();

    /**
     * Do some cleanup.
     */
    public abstract void destroy();

    /**
     * Add the given PoolUpdater as the Observer.
     *
     * @see #setObserver(Observer)
     */
    public void init() {
        if (observer == null) {
            throw new DruidRuntimeException("No Observer(such as PoolUpdater) specified.");
        }
        this.addObserver(observer);
    }

    /**
     * 复用同名重载，实际传入 refresh()。
     *
     * Fire the refresh() method and notify the Observer.
     *
     * @see #refresh()
     * @see #update(List)
     */
    public void update() {
        update(refresh());
    }

    /**
     * Notify the Observer.
     */
    public void update(List<NodeEvent> events) {
        if (events != null && !events.isEmpty()) {
            this.lastUpdateTime = new Date();
            NodeEvent[] arr = new NodeEvent[events.size()];
            for (int i = 0; i < events.size(); i++) {
                arr[i] = events.get(i);
            }
            this.setChanged();
            this.notifyObservers(arr);
        }
    }

    /** 向调用方提供当前对象持有的 Observer，底层引用保存在 observer。 */
    public Observer getObserver() {
        return observer;
    }

    /** 用传入的 Observer 替换当前 Observer 属性引用。 */
    public void setObserver(Observer observer) {
        this.observer = observer;
    }

    /** 向调用方提供当前对象持有的 Date，底层引用保存在 lastUpdateTime。 */
    public Date getLastUpdateTime() {
        return lastUpdateTime;
    }

    /** 用传入的 Date 替换当前 LastUpdateTime 属性引用。 */
    public void setLastUpdateTime(Date lastUpdateTime) {
        this.lastUpdateTime = lastUpdateTime;
    }

    /** 向调用方提供当前对象持有的 Properties，底层引用保存在 properties。 */
    public Properties getProperties() {
        return properties;
    }

    /** 用传入的 Properties 替换当前 Properties 属性引用。 */
    public void setProperties(Properties properties) {
        this.properties = properties;
    }

    public String getPrefix() {
        return prefix;
    }

    /** 将 prefix 文本写入当前 NodeListener 实例。 */
    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }
}
