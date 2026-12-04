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
package com.alibaba.druid.support.profile;

import java.util.LinkedHashMap;
import java.util.Map;

/** 维护线程内的调用父子关系。enter 压入当前项，release 恢复父项，再按父名、当前名与类型累计执行次数和耗时。 */
public class Profiler {
    public static final String PROFILE_TYPE_WEB = "WEB";
    public static final String PROFILE_TYPE_SPRING = "SPRING";
    public static final String PROFILE_TYPE_SQL = "SQL";

    private static ThreadLocal<Map<ProfileEntryKey, ProfileEntryReqStat>> statsMapLocal = new ThreadLocal<Map<ProfileEntryKey, ProfileEntryReqStat>>();

    /** 每个线程当前的性能记录项，通过父项恢复嵌套调用上下文。 */
    private static final ThreadLocal<ProfileEntry> currentLocal = new ThreadLocal<ProfileEntry>();

    /** 以 statsMapLocal 不等于 null 为成立条件。 */
    public static boolean isEnable() {
        return statsMapLocal != null;
    }

    /** 以当前项为父创建新的性能记录项。父名称、当前名称和类型一起作为聚合键，当前线程随后指向新项。 */
    public static void enter(String name, String type) {
        if (!isEnable()) {
            return;
        }

        ProfileEntry parent = currentLocal.get();
        String parentName = null;
        if (parent != null) {
            parentName = parent.getName();
        }

        ProfileEntryKey key = new ProfileEntryKey(parentName, name, type);
        ProfileEntry entry = new ProfileEntry(parent, key);

        currentLocal.set(entry);
    }

    /** 由 currentLocal.get 完成返回值计算。 */
    public static ProfileEntry current() {
        return currentLocal.get();
    }

    /** 先将当前项退回父项。线程存在请求统计表时，把这段调用的次数和纳秒耗时累积到对应键。 */
    public static void release(long nanos) {
        ProfileEntry current = currentLocal.get();
        if (current == null) {
            return;
        }

        currentLocal.set(current.getParent());

        ProfileEntryReqStat stat = null;
        Map<ProfileEntryKey, ProfileEntryReqStat> statsMap = statsMapLocal.get();
        if (statsMap == null) {
            return;
        }

        stat = statsMap.get(current.getKey());

        if (stat == null) {
            stat = new ProfileEntryReqStat();
            statsMap.put(current.getKey(), stat);
        }

        stat.incrementExecuteCount();
        stat.addExecuteTimeNanos(nanos);
    }

    /** 由 statsMapLocal.get 完成返回值计算。 */
    public static Map<ProfileEntryKey, ProfileEntryReqStat> getStatsMap() {
        return statsMapLocal.get();
    }

    /** 为当前线程建立本次请求自己的统计表，相同父子名称和类型的调用可以在请求内累计。 */
    public static void initLocal() {
        statsMapLocal.set(new LinkedHashMap<ProfileEntryKey, ProfileEntryReqStat>());
    }

    /** 通过 statsMapLocal.remove 更新内部集合。 */
    public static void removeLocal() {
        statsMapLocal.remove();
    }
}
