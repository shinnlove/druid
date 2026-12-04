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
package com.alibaba.druid.support.http.stat;

import com.alibaba.druid.support.monitor.annotation.AggregateType;
import com.alibaba.druid.support.monitor.annotation.MField;
import com.alibaba.druid.support.monitor.annotation.MTable;

import java.util.LinkedHashMap;
import java.util.Map;

/** WebAppStatValue 将 contextPath、正在执行数、最大并发数、requestCount 计数等保存在同一对象中，供相应的统计、配置或结果读取入口使用。 */
@MTable(name = "druid_webapp")
public class WebAppStatValue {
    @MField(groupBy = true, aggregate = AggregateType.None)
    String contextPath;

    @MField(aggregate = AggregateType.Last)
    int runningCount;

    @MField(aggregate = AggregateType.Max)
    int concurrentMax;

    @MField(aggregate = AggregateType.Sum)
    long requestCount;

    @MField(aggregate = AggregateType.Last)
    long sessionCount;

    @MField(aggregate = AggregateType.Sum)
    long jdbcFetchRowCount;

    @MField(aggregate = AggregateType.Sum)
    long jdbcUpdateCount;

    @MField(aggregate = AggregateType.Sum)
    long jdbcExecuteCount;

    @MField(aggregate = AggregateType.Sum)
    long jdbcExecuteTimeNano;

    @MField(aggregate = AggregateType.Sum)
    long jdbcCommitCount;

    @MField(aggregate = AggregateType.Sum)
    long jdbcRollbackCount;

    @MField(aggregate = AggregateType.Sum)
    long osMacOSXCount;

    @MField(aggregate = AggregateType.Sum)
    long osWindowsCount;

    @MField(aggregate = AggregateType.Sum)
    long osLinuxCount;

    @MField(aggregate = AggregateType.Sum)
    long osSymbianCount;

    @MField(aggregate = AggregateType.Sum)
    long osFreeBSDCount;

    @MField(aggregate = AggregateType.Sum)
    long osOpenBSDCount;

    @MField(aggregate = AggregateType.Sum)
    long osAndroidCount;

    @MField(aggregate = AggregateType.Sum)
    long osWindows98Count;

    @MField(aggregate = AggregateType.Sum)
    long osWindowsXPCount;

    @MField(aggregate = AggregateType.Sum)
    long osWindows2000Count;

    @MField(aggregate = AggregateType.Sum)
    long osWindowsVistaCount;

    @MField(aggregate = AggregateType.Sum)
    long osWindows7Count;

    @MField(aggregate = AggregateType.Sum)
    long osWindows8Count;
    @MField(aggregate = AggregateType.Sum)
    long osAndroid15Count;
    @MField(aggregate = AggregateType.Sum)
    long osAndroid16Count;
    @MField(aggregate = AggregateType.Sum)
    long osAndroid20Count;
    @MField(aggregate = AggregateType.Sum)
    long osAndroid21Count;
    @MField(aggregate = AggregateType.Sum)
    long osAndroid22Count;
    @MField(aggregate = AggregateType.Sum)
    long osAndroid23Count;
    @MField(aggregate = AggregateType.Sum)
    long osAndroid30Count;
    @MField(aggregate = AggregateType.Sum)
    long osAndroid31Count;
    @MField(aggregate = AggregateType.Sum)
    long osAndroid32Count;
    @MField(aggregate = AggregateType.Sum)
    long osAndroid40Count;
    @MField(aggregate = AggregateType.Sum)
    long osAndroid41Count;
    @MField(aggregate = AggregateType.Sum)
    long osAndroid42Count;
    @MField(aggregate = AggregateType.Sum)
    long osAndroid43Count;

    @MField(aggregate = AggregateType.Sum)
    long osLinuxUbuntuCount;

    @MField(aggregate = AggregateType.Sum)
    long browserIECount;
    @MField(aggregate = AggregateType.Sum)
    long browserFirefoxCount;
    @MField(aggregate = AggregateType.Sum)
    long browserChromeCount;
    @MField(aggregate = AggregateType.Sum)
    long browserSafariCount;
    @MField(aggregate = AggregateType.Sum)
    long browserOperaCount;

    @MField(aggregate = AggregateType.Sum)
    long browserIE5Count;
    @MField(aggregate = AggregateType.Sum)
    long browserIE6Count;
    @MField(aggregate = AggregateType.Sum)
    long browserIE7Count;
    @MField(aggregate = AggregateType.Sum)
    long browserIE8Count;
    @MField(aggregate = AggregateType.Sum)
    long browserIE9Count;
    @MField(aggregate = AggregateType.Sum)
    long browserIE10Count;

    @MField(aggregate = AggregateType.Sum)
    long browser360SECount;
    @MField(aggregate = AggregateType.Sum)
    long deviceAndroidCount;
    @MField(aggregate = AggregateType.Sum)
    long deviceIpadCount;
    @MField(aggregate = AggregateType.Sum)
    long deviceIphoneCount;
    @MField(aggregate = AggregateType.Sum)
    long deviceWindowsPhoneCount;

    @MField(aggregate = AggregateType.Sum)
    long botCount;
    @MField(aggregate = AggregateType.Sum)
    long botBaiduCount;
    @MField(aggregate = AggregateType.Sum)
    long botYoudaoCount;
    @MField(aggregate = AggregateType.Sum)
    long botGoogleCount;
    @MField(aggregate = AggregateType.Sum)
    long botMsnCount;
    @MField(aggregate = AggregateType.Sum)
    long botBingCount;
    @MField(aggregate = AggregateType.Sum)
    long botSosoCount;
    @MField(aggregate = AggregateType.Sum)
    long botSogouCount;
    @MField(aggregate = AggregateType.Sum)
    long botYahooCount;

    /** 读取 WebAppStatValue 保存的 contextPath 字符串。 */
    public String getContextPath() {
        return contextPath;
    }

    /** 将 contextPath 文本写入当前 WebAppStatValue 实例。 */
    public void setContextPath(String contextPath) {
        this.contextPath = contextPath;
    }

    /** 读取正在执行数，结果来自当前对象的 runningCount 字段。 */
    public int getRunningCount() {
        return runningCount;
    }

    /** 更新正在执行数，后续读取使用当前字段 runningCount。 */
    public void setRunningCount(int runningCount) {
        this.runningCount = runningCount;
    }

    /** 读取最大并发数，结果来自当前对象的 concurrentMax 字段。 */
    public int getConcurrentMax() {
        return concurrentMax;
    }

    /** 更新最大并发数，后续读取使用当前字段 concurrentMax。 */
    public void setConcurrentMax(int concurrentMax) {
        this.concurrentMax = concurrentMax;
    }

    /** 读取 requestCount 计数，结果来自当前对象的 requestCount 字段。 */
    public long getRequestCount() {
        return requestCount;
    }

    /** 更新 requestCount 计数，后续读取使用当前字段 requestCount。 */
    public void setRequestCount(long requestCount) {
        this.requestCount = requestCount;
    }

    /** 读取 sessionCount 计数，结果来自当前对象的 sessionCount 字段。 */
    public long getSessionCount() {
        return sessionCount;
    }

    /** 更新 sessionCount 计数，后续读取使用当前字段 sessionCount。 */
    public void setSessionCount(long sessionCount) {
        this.sessionCount = sessionCount;
    }

    /** 读取 jdbcFetchRowCount 计数，结果来自当前对象的 jdbcFetchRowCount 字段。 */
    public long getJdbcFetchRowCount() {
        return jdbcFetchRowCount;
    }

    /** 更新 jdbcFetchRowCount 计数，后续读取使用当前字段 jdbcFetchRowCount。 */
    public void setJdbcFetchRowCount(long jdbcFetchRowCount) {
        this.jdbcFetchRowCount = jdbcFetchRowCount;
    }

    /** 读取 jdbcUpdateCount 计数，结果来自当前对象的 jdbcUpdateCount 字段。 */
    public long getJdbcUpdateCount() {
        return jdbcUpdateCount;
    }

    /** 更新 jdbcUpdateCount 计数，后续读取使用当前字段 jdbcUpdateCount。 */
    public void setJdbcUpdateCount(long jdbcUpdateCount) {
        this.jdbcUpdateCount = jdbcUpdateCount;
    }

    /** 读取 jdbcExecuteCount 计数，结果来自当前对象的 jdbcExecuteCount 字段。 */
    public long getJdbcExecuteCount() {
        return jdbcExecuteCount;
    }

    /** 更新 jdbcExecuteCount 计数，后续读取使用当前字段 jdbcExecuteCount。 */
    public void setJdbcExecuteCount(long jdbcExecuteCount) {
        this.jdbcExecuteCount = jdbcExecuteCount;
    }

    /** 读取 jdbcExecuteTimeNano 纳秒值，结果来自当前对象的 jdbcExecuteTimeNano 字段。 */
    public long getJdbcExecuteTimeNano() {
        return jdbcExecuteTimeNano;
    }

    /** 更新 jdbcExecuteTimeNano 纳秒值，后续读取使用当前字段 jdbcExecuteTimeNano。 */
    public void setJdbcExecuteTimeNano(long jdbcExecuteTimeNano) {
        this.jdbcExecuteTimeNano = jdbcExecuteTimeNano;
    }

    /** 读取 jdbcCommitCount 计数，结果来自当前对象的 jdbcCommitCount 字段。 */
    public long getJdbcCommitCount() {
        return jdbcCommitCount;
    }

    /** 更新 jdbcCommitCount 计数，后续读取使用当前字段 jdbcCommitCount。 */
    public void setJdbcCommitCount(long jdbcCommitCount) {
        this.jdbcCommitCount = jdbcCommitCount;
    }

    /** 读取 jdbcRollbackCount 计数，结果来自当前对象的 jdbcRollbackCount 字段。 */
    public long getJdbcRollbackCount() {
        return jdbcRollbackCount;
    }

    /** 更新 jdbcRollbackCount 计数，后续读取使用当前字段 jdbcRollbackCount。 */
    public void setJdbcRollbackCount(long jdbcRollbackCount) {
        this.jdbcRollbackCount = jdbcRollbackCount;
    }

    /** 读取 osMacOSXCount 计数，结果来自当前对象的 osMacOSXCount 字段。 */
    public long getOsMacOSXCount() {
        return osMacOSXCount;
    }

    /** 更新 osMacOSXCount 计数，后续读取使用当前字段 osMacOSXCount。 */
    public void setOsMacOSXCount(long osMacOSXCount) {
        this.osMacOSXCount = osMacOSXCount;
    }

    /** 读取 osWindowsCount 计数，结果来自当前对象的 osWindowsCount 字段。 */
    public long getOsWindowsCount() {
        return osWindowsCount;
    }

    /** 更新 osWindowsCount 计数，后续读取使用当前字段 osWindowsCount。 */
    public void setOsWindowsCount(long osWindowsCount) {
        this.osWindowsCount = osWindowsCount;
    }

    /** 读取 osLinuxCount 计数，结果来自当前对象的 osLinuxCount 字段。 */
    public long getOsLinuxCount() {
        return osLinuxCount;
    }

    /** 更新 osLinuxCount 计数，后续读取使用当前字段 osLinuxCount。 */
    public void setOsLinuxCount(long osLinuxCount) {
        this.osLinuxCount = osLinuxCount;
    }

    /** 读取 osSymbianCount 计数，结果来自当前对象的 osSymbianCount 字段。 */
    public long getOsSymbianCount() {
        return osSymbianCount;
    }

    /** 更新 osSymbianCount 计数，后续读取使用当前字段 osSymbianCount。 */
    public void setOsSymbianCount(long osSymbianCount) {
        this.osSymbianCount = osSymbianCount;
    }

    /** 读取 osFreeBSDCount 计数，结果来自当前对象的 osFreeBSDCount 字段。 */
    public long getOsFreeBSDCount() {
        return osFreeBSDCount;
    }

    /** 更新 osFreeBSDCount 计数，后续读取使用当前字段 osFreeBSDCount。 */
    public void setOsFreeBSDCount(long osFreeBSDCount) {
        this.osFreeBSDCount = osFreeBSDCount;
    }

    /** 读取 osOpenBSDCount 计数，结果来自当前对象的 osOpenBSDCount 字段。 */
    public long getOsOpenBSDCount() {
        return osOpenBSDCount;
    }

    /** 更新 osOpenBSDCount 计数，后续读取使用当前字段 osOpenBSDCount。 */
    public void setOsOpenBSDCount(long osOpenBSDCount) {
        this.osOpenBSDCount = osOpenBSDCount;
    }

    /** 读取 osAndroidCount 计数，结果来自当前对象的 osAndroidCount 字段。 */
    public long getOsAndroidCount() {
        return osAndroidCount;
    }

    /** 更新 osAndroidCount 计数，后续读取使用当前字段 osAndroidCount。 */
    public void setOsAndroidCount(long osAndroidCount) {
        this.osAndroidCount = osAndroidCount;
    }

    /** 读取 osWindows98Count 计数，结果来自当前对象的 osWindows98Count 字段。 */
    public long getOsWindows98Count() {
        return osWindows98Count;
    }

    /** 更新 osWindows98Count 计数，后续读取使用当前字段 osWindows98Count。 */
    public void setOsWindows98Count(long osWindows98Count) {
        this.osWindows98Count = osWindows98Count;
    }

    /** 读取 osWindowsXPCount 计数，结果来自当前对象的 osWindowsXPCount 字段。 */
    public long getOsWindowsXPCount() {
        return osWindowsXPCount;
    }

    /** 更新 osWindowsXPCount 计数，后续读取使用当前字段 osWindowsXPCount。 */
    public void setOsWindowsXPCount(long osWindowsXPCount) {
        this.osWindowsXPCount = osWindowsXPCount;
    }

    /** 读取 osWindows2000Count 计数，结果来自当前对象的 osWindows2000Count 字段。 */
    public long getOsWindows2000Count() {
        return osWindows2000Count;
    }

    /** 更新 osWindows2000Count 计数，后续读取使用当前字段 osWindows2000Count。 */
    public void setOsWindows2000Count(long osWindows2000Count) {
        this.osWindows2000Count = osWindows2000Count;
    }

    /** 读取 osWindowsVistaCount 计数，结果来自当前对象的 osWindowsVistaCount 字段。 */
    public long getOsWindowsVistaCount() {
        return osWindowsVistaCount;
    }

    /** 更新 osWindowsVistaCount 计数，后续读取使用当前字段 osWindowsVistaCount。 */
    public void setOsWindowsVistaCount(long osWindowsVistaCount) {
        this.osWindowsVistaCount = osWindowsVistaCount;
    }

    /** 读取 osWindows7Count 计数，结果来自当前对象的 osWindows7Count 字段。 */
    public long getOsWindows7Count() {
        return osWindows7Count;
    }

    /** 更新 osWindows7Count 计数，后续读取使用当前字段 osWindows7Count。 */
    public void setOsWindows7Count(long osWindows7Count) {
        this.osWindows7Count = osWindows7Count;
    }

    /** 读取 osWindows8Count 计数，结果来自当前对象的 osWindows8Count 字段。 */
    public long getOsWindows8Count() {
        return osWindows8Count;
    }

    /** 更新 osWindows8Count 计数，后续读取使用当前字段 osWindows8Count。 */
    public void setOsWindows8Count(long osWindows8Count) {
        this.osWindows8Count = osWindows8Count;
    }

    /** 读取 osAndroid15Count 计数，结果来自当前对象的 osAndroid15Count 字段。 */
    public long getOsAndroid15Count() {
        return osAndroid15Count;
    }

    /** 更新 osAndroid15Count 计数，后续读取使用当前字段 osAndroid15Count。 */
    public void setOsAndroid15Count(long osAndroid15Count) {
        this.osAndroid15Count = osAndroid15Count;
    }

    /** 读取 osAndroid16Count 计数，结果来自当前对象的 osAndroid16Count 字段。 */
    public long getOsAndroid16Count() {
        return osAndroid16Count;
    }

    /** 更新 osAndroid16Count 计数，后续读取使用当前字段 osAndroid16Count。 */
    public void setOsAndroid16Count(long osAndroid16Count) {
        this.osAndroid16Count = osAndroid16Count;
    }

    /** 读取 osAndroid20Count 计数，结果来自当前对象的 osAndroid20Count 字段。 */
    public long getOsAndroid20Count() {
        return osAndroid20Count;
    }

    /** 更新 osAndroid20Count 计数，后续读取使用当前字段 osAndroid20Count。 */
    public void setOsAndroid20Count(long osAndroid20Count) {
        this.osAndroid20Count = osAndroid20Count;
    }

    /** 读取 osAndroid21Count 计数，结果来自当前对象的 osAndroid21Count 字段。 */
    public long getOsAndroid21Count() {
        return osAndroid21Count;
    }

    /** 更新 osAndroid21Count 计数，后续读取使用当前字段 osAndroid21Count。 */
    public void setOsAndroid21Count(long osAndroid21Count) {
        this.osAndroid21Count = osAndroid21Count;
    }

    /** 读取 osAndroid22Count 计数，结果来自当前对象的 osAndroid22Count 字段。 */
    public long getOsAndroid22Count() {
        return osAndroid22Count;
    }

    /** 更新 osAndroid22Count 计数，后续读取使用当前字段 osAndroid22Count。 */
    public void setOsAndroid22Count(long osAndroid22Count) {
        this.osAndroid22Count = osAndroid22Count;
    }

    /** 读取 osAndroid23Count 计数，结果来自当前对象的 osAndroid23Count 字段。 */
    public long getOsAndroid23Count() {
        return osAndroid23Count;
    }

    /** 更新 osAndroid23Count 计数，后续读取使用当前字段 osAndroid23Count。 */
    public void setOsAndroid23Count(long osAndroid23Count) {
        this.osAndroid23Count = osAndroid23Count;
    }

    /** 读取 osAndroid30Count 计数，结果来自当前对象的 osAndroid30Count 字段。 */
    public long getOsAndroid30Count() {
        return osAndroid30Count;
    }

    /** 更新 osAndroid30Count 计数，后续读取使用当前字段 osAndroid30Count。 */
    public void setOsAndroid30Count(long osAndroid30Count) {
        this.osAndroid30Count = osAndroid30Count;
    }

    /** 读取 osAndroid31Count 计数，结果来自当前对象的 osAndroid31Count 字段。 */
    public long getOsAndroid31Count() {
        return osAndroid31Count;
    }

    /** 更新 osAndroid31Count 计数，后续读取使用当前字段 osAndroid31Count。 */
    public void setOsAndroid31Count(long osAndroid31Count) {
        this.osAndroid31Count = osAndroid31Count;
    }

    /** 读取 osAndroid32Count 计数，结果来自当前对象的 osAndroid32Count 字段。 */
    public long getOsAndroid32Count() {
        return osAndroid32Count;
    }

    /** 更新 osAndroid32Count 计数，后续读取使用当前字段 osAndroid32Count。 */
    public void setOsAndroid32Count(long osAndroid32Count) {
        this.osAndroid32Count = osAndroid32Count;
    }

    /** 读取 osAndroid40Count 计数，结果来自当前对象的 osAndroid40Count 字段。 */
    public long getOsAndroid40Count() {
        return osAndroid40Count;
    }

    /** 更新 osAndroid40Count 计数，后续读取使用当前字段 osAndroid40Count。 */
    public void setOsAndroid40Count(long osAndroid40Count) {
        this.osAndroid40Count = osAndroid40Count;
    }

    /** 读取 osAndroid41Count 计数，结果来自当前对象的 osAndroid41Count 字段。 */
    public long getOsAndroid41Count() {
        return osAndroid41Count;
    }

    /** 更新 osAndroid41Count 计数，后续读取使用当前字段 osAndroid41Count。 */
    public void setOsAndroid41Count(long osAndroid41Count) {
        this.osAndroid41Count = osAndroid41Count;
    }

    /** 读取 osAndroid42Count 计数，结果来自当前对象的 osAndroid42Count 字段。 */
    public long getOsAndroid42Count() {
        return osAndroid42Count;
    }

    /** 更新 osAndroid42Count 计数，后续读取使用当前字段 osAndroid42Count。 */
    public void setOsAndroid42Count(long osAndroid42Count) {
        this.osAndroid42Count = osAndroid42Count;
    }

    /** 读取 osAndroid43Count 计数，结果来自当前对象的 osAndroid43Count 字段。 */
    public long getOsAndroid43Count() {
        return osAndroid43Count;
    }

    /** 更新 osAndroid43Count 计数，后续读取使用当前字段 osAndroid43Count。 */
    public void setOsAndroid43Count(long osAndroid43Count) {
        this.osAndroid43Count = osAndroid43Count;
    }

    /** 读取 osLinuxUbuntuCount 计数，结果来自当前对象的 osLinuxUbuntuCount 字段。 */
    public long getOsLinuxUbuntuCount() {
        return osLinuxUbuntuCount;
    }

    /** 更新 osLinuxUbuntuCount 计数，后续读取使用当前字段 osLinuxUbuntuCount。 */
    public void setOsLinuxUbuntuCount(long osLinuxUbuntuCount) {
        this.osLinuxUbuntuCount = osLinuxUbuntuCount;
    }

    /** 读取 browserIECount 计数，结果来自当前对象的 browserIECount 字段。 */
    public long getBrowserIECount() {
        return browserIECount;
    }

    /** 更新 browserIECount 计数，后续读取使用当前字段 browserIECount。 */
    public void setBrowserIECount(long browserIECount) {
        this.browserIECount = browserIECount;
    }

    /** 读取 browserFirefoxCount 计数，结果来自当前对象的 browserFirefoxCount 字段。 */
    public long getBrowserFirefoxCount() {
        return browserFirefoxCount;
    }

    /** 更新 browserFirefoxCount 计数，后续读取使用当前字段 browserFirefoxCount。 */
    public void setBrowserFirefoxCount(long browserFirefoxCount) {
        this.browserFirefoxCount = browserFirefoxCount;
    }

    /** 读取 browserChromeCount 计数，结果来自当前对象的 browserChromeCount 字段。 */
    public long getBrowserChromeCount() {
        return browserChromeCount;
    }

    /** 更新 browserChromeCount 计数，后续读取使用当前字段 browserChromeCount。 */
    public void setBrowserChromeCount(long browserChromeCount) {
        this.browserChromeCount = browserChromeCount;
    }

    /** 读取 browserSafariCount 计数，结果来自当前对象的 browserSafariCount 字段。 */
    public long getBrowserSafariCount() {
        return browserSafariCount;
    }

    /** 更新 browserSafariCount 计数，后续读取使用当前字段 browserSafariCount。 */
    public void setBrowserSafariCount(long browserSafariCount) {
        this.browserSafariCount = browserSafariCount;
    }

    /** 读取 browserOperaCount 计数，结果来自当前对象的 browserOperaCount 字段。 */
    public long getBrowserOperaCount() {
        return browserOperaCount;
    }

    /** 更新 browserOperaCount 计数，后续读取使用当前字段 browserOperaCount。 */
    public void setBrowserOperaCount(long browserOperaCount) {
        this.browserOperaCount = browserOperaCount;
    }

    /** 读取 browserIE5Count 计数，结果来自当前对象的 browserIE5Count 字段。 */
    public long getBrowserIE5Count() {
        return browserIE5Count;
    }

    /** 更新 browserIE5Count 计数，后续读取使用当前字段 browserIE5Count。 */
    public void setBrowserIE5Count(long browserIE5Count) {
        this.browserIE5Count = browserIE5Count;
    }

    /** 读取 browserIE6Count 计数，结果来自当前对象的 browserIE6Count 字段。 */
    public long getBrowserIE6Count() {
        return browserIE6Count;
    }

    /** 更新 browserIE6Count 计数，后续读取使用当前字段 browserIE6Count。 */
    public void setBrowserIE6Count(long browserIE6Count) {
        this.browserIE6Count = browserIE6Count;
    }

    /** 读取 browserIE7Count 计数，结果来自当前对象的 browserIE7Count 字段。 */
    public long getBrowserIE7Count() {
        return browserIE7Count;
    }

    /** 更新 browserIE7Count 计数，后续读取使用当前字段 browserIE7Count。 */
    public void setBrowserIE7Count(long browserIE7Count) {
        this.browserIE7Count = browserIE7Count;
    }

    /** 读取 browserIE8Count 计数，结果来自当前对象的 browserIE8Count 字段。 */
    public long getBrowserIE8Count() {
        return browserIE8Count;
    }

    /** 更新 browserIE8Count 计数，后续读取使用当前字段 browserIE8Count。 */
    public void setBrowserIE8Count(long browserIE8Count) {
        this.browserIE8Count = browserIE8Count;
    }

    /** 读取 browserIE9Count 计数，结果来自当前对象的 browserIE9Count 字段。 */
    public long getBrowserIE9Count() {
        return browserIE9Count;
    }

    /** 更新 browserIE9Count 计数，后续读取使用当前字段 browserIE9Count。 */
    public void setBrowserIE9Count(long browserIE9Count) {
        this.browserIE9Count = browserIE9Count;
    }

    /** 读取 browserIE10Count 计数，结果来自当前对象的 browserIE10Count 字段。 */
    public long getBrowserIE10Count() {
        return browserIE10Count;
    }

    /** 更新 browserIE10Count 计数，后续读取使用当前字段 browserIE10Count。 */
    public void setBrowserIE10Count(long browserIE10Count) {
        this.browserIE10Count = browserIE10Count;
    }

    /** 读取 browser360SECount 计数，结果来自当前对象的 browser360SECount 字段。 */
    public long getBrowser360SECount() {
        return browser360SECount;
    }

    /** 更新 browser360SECount 计数，后续读取使用当前字段 browser360SECount。 */
    public void setBrowser360SECount(long browser360seCount) {
        browser360SECount = browser360seCount;
    }

    /** 读取 deviceAndroidCount 计数，结果来自当前对象的 deviceAndroidCount 字段。 */
    public long getDeviceAndroidCount() {
        return deviceAndroidCount;
    }

    /** 更新 deviceAndroidCount 计数，后续读取使用当前字段 deviceAndroidCount。 */
    public void setDeviceAndroidCount(long deviceAndroidCount) {
        this.deviceAndroidCount = deviceAndroidCount;
    }

    /** 读取 deviceIpadCount 计数，结果来自当前对象的 deviceIpadCount 字段。 */
    public long getDeviceIpadCount() {
        return deviceIpadCount;
    }

    /** 更新 deviceIpadCount 计数，后续读取使用当前字段 deviceIpadCount。 */
    public void setDeviceIpadCount(long deviceIpadCount) {
        this.deviceIpadCount = deviceIpadCount;
    }

    /** 读取 deviceIphoneCount 计数，结果来自当前对象的 deviceIphoneCount 字段。 */
    public long getDeviceIphoneCount() {
        return deviceIphoneCount;
    }

    /** 更新 deviceIphoneCount 计数，后续读取使用当前字段 deviceIphoneCount。 */
    public void setDeviceIphoneCount(long deviceIphoneCount) {
        this.deviceIphoneCount = deviceIphoneCount;
    }

    /** 读取 deviceWindowsPhoneCount 计数，结果来自当前对象的 deviceWindowsPhoneCount 字段。 */
    public long getDeviceWindowsPhoneCount() {
        return deviceWindowsPhoneCount;
    }

    /** 更新 deviceWindowsPhoneCount 计数，后续读取使用当前字段 deviceWindowsPhoneCount。 */
    public void setDeviceWindowsPhoneCount(long deviceWindowsPhoneCount) {
        this.deviceWindowsPhoneCount = deviceWindowsPhoneCount;
    }

    /** 读取 botCount 计数，结果来自当前对象的 botCount 字段。 */
    public long getBotCount() {
        return botCount;
    }

    /** 更新 botCount 计数，后续读取使用当前字段 botCount。 */
    public void setBotCount(long botCount) {
        this.botCount = botCount;
    }

    /** 读取 botBaiduCount 计数，结果来自当前对象的 botBaiduCount 字段。 */
    public long getBotBaiduCount() {
        return botBaiduCount;
    }

    /** 更新 botBaiduCount 计数，后续读取使用当前字段 botBaiduCount。 */
    public void setBotBaiduCount(long botBaiduCount) {
        this.botBaiduCount = botBaiduCount;
    }

    /** 读取 botYoudaoCount 计数，结果来自当前对象的 botYoudaoCount 字段。 */
    public long getBotYoudaoCount() {
        return botYoudaoCount;
    }

    /** 更新 botYoudaoCount 计数，后续读取使用当前字段 botYoudaoCount。 */
    public void setBotYoudaoCount(long botYoudaoCount) {
        this.botYoudaoCount = botYoudaoCount;
    }

    /** 读取 botGoogleCount 计数，结果来自当前对象的 botGoogleCount 字段。 */
    public long getBotGoogleCount() {
        return botGoogleCount;
    }

    /** 更新 botGoogleCount 计数，后续读取使用当前字段 botGoogleCount。 */
    public void setBotGoogleCount(long botGoogleCount) {
        this.botGoogleCount = botGoogleCount;
    }

    /** 读取 botMsnCount 计数，结果来自当前对象的 botMsnCount 字段。 */
    public long getBotMsnCount() {
        return botMsnCount;
    }

    /** 更新 botMsnCount 计数，后续读取使用当前字段 botMsnCount。 */
    public void setBotMsnCount(long botMsnCount) {
        this.botMsnCount = botMsnCount;
    }

    /** 读取 botBingCount 计数，结果来自当前对象的 botBingCount 字段。 */
    public long getBotBingCount() {
        return botBingCount;
    }

    /** 更新 botBingCount 计数，后续读取使用当前字段 botBingCount。 */
    public void setBotBingCount(long botBingCount) {
        this.botBingCount = botBingCount;
    }

    /** 读取 botSosoCount 计数，结果来自当前对象的 botSosoCount 字段。 */
    public long getBotSosoCount() {
        return botSosoCount;
    }

    /** 更新 botSosoCount 计数，后续读取使用当前字段 botSosoCount。 */
    public void setBotSosoCount(long botSosoCount) {
        this.botSosoCount = botSosoCount;
    }

    /** 读取 botSogouCount 计数，结果来自当前对象的 botSogouCount 字段。 */
    public long getBotSogouCount() {
        return botSogouCount;
    }

    /** 更新 botSogouCount 计数，后续读取使用当前字段 botSogouCount。 */
    public void setBotSogouCount(long botSogouCount) {
        this.botSogouCount = botSogouCount;
    }

    /** 读取 botYahooCount 计数，结果来自当前对象的 botYahooCount 字段。 */
    public long getBotYahooCount() {
        return botYahooCount;
    }

    /** 更新 botYahooCount 计数，后续读取使用当前字段 botYahooCount。 */
    public void setBotYahooCount(long botYahooCount) {
        this.botYahooCount = botYahooCount;
    }

    /** 从内部计时值换算 getJdbcExecuteTimeMillis 所用单位，计算为 getJdbcExecuteTimeNano() / (1000 * 1000)。 */
    public long getJdbcExecuteTimeMillis() {
        return getJdbcExecuteTimeNano() / (1000 * 1000);
    }

    /** 生成可供读取的字段映射，包含 ContextPath、RunningCount、ConcurrentMax、RequestCount 等。 */
    public Map<String, Object> getStatData() {
        Map<String, Object> data = new LinkedHashMap<String, Object>();

        data.put("ContextPath", this.getContextPath());
        data.put("RunningCount", this.getRunningCount());
        data.put("ConcurrentMax", this.getConcurrentMax());
        data.put("RequestCount", this.getRequestCount());
        final long sessions = this.getSessionCount();
        data.put("SessionCount", sessions);

        data.put("JdbcCommitCount", this.getJdbcCommitCount());
        data.put("JdbcRollbackCount", this.getJdbcRollbackCount());

        data.put("JdbcExecuteCount", this.getJdbcExecuteCount());
        data.put("JdbcExecuteTimeMillis", this.getJdbcExecuteTimeMillis());
        data.put("JdbcFetchRowCount", this.getJdbcFetchRowCount());
        data.put("JdbcUpdateCount", this.getJdbcUpdateCount());
        if (sessions < 1) {
            return data;
        }
        data.put("OSMacOSXCount", this.getOsMacOSXCount());
        data.put("OSWindowsCount", this.getOsWindowsCount());
        data.put("OSLinuxCount", this.getOsLinuxCount());
        data.put("OSSymbianCount", this.getOsSymbianCount());
        data.put("OSFreeBSDCount", this.getOsFreeBSDCount());
        data.put("OSOpenBSDCount", this.getOsOpenBSDCount());
        data.put("OSAndroidCount", this.getOsAndroidCount());
        data.put("OSWindows98Count", this.getOsWindows98Count());
        data.put("OSWindowsXPCount", this.getOsWindowsXPCount());
        data.put("OSWindows2000Count", this.getOsWindows2000Count());
        data.put("OSWindowsVistaCount", this.getOsWindowsVistaCount());
        data.put("OSWindows7Count", this.getOsWindows7Count());
        data.put("OSWindows8Count", this.getOsWindows8Count());

        data.put("OSAndroid15Count", this.getOsAndroid15Count());
        data.put("OSAndroid16Count", this.getOsAndroid16Count());
        data.put("OSAndroid20Count", this.getOsAndroid20Count());
        data.put("OSAndroid21Count", this.getOsAndroid21Count());
        data.put("OSAndroid22Count", this.getOsAndroid22Count());
        data.put("OSAndroid23Count", this.getOsAndroid23Count());
        data.put("OSAndroid30Count", this.getOsAndroid30Count());
        data.put("OSAndroid31Count", this.getOsAndroid31Count());
        data.put("OSAndroid32Count", this.getOsAndroid32Count());
        data.put("OSAndroid40Count", this.getOsAndroid40Count());
        data.put("OSAndroid41Count", this.getOsAndroid41Count());
        data.put("OSAndroid42Count", this.getOsAndroid42Count());
        data.put("OSAndroid43Count", this.getOsAndroid43Count());
        data.put("OSLinuxUbuntuCount", this.getOsLinuxUbuntuCount());

        data.put("BrowserIECount", this.getBrowserIECount());
        data.put("BrowserFirefoxCount", this.getBrowserFirefoxCount());
        data.put("BrowserChromeCount", this.getBrowserChromeCount());
        data.put("BrowserSafariCount", this.getBrowserSafariCount());
        data.put("BrowserOperaCount", this.getBrowserOperaCount());

        data.put("BrowserIE5Count", this.getBrowserIE5Count());
        data.put("BrowserIE6Count", this.getBrowserIE6Count());
        data.put("BrowserIE7Count", this.getBrowserIE7Count());
        data.put("BrowserIE8Count", this.getBrowserIE8Count());
        data.put("BrowserIE9Count", this.getBrowserIE9Count());
        data.put("BrowserIE10Count", this.getBrowserIE10Count());

        data.put("Browser360SECount", this.getBrowser360SECount());
        data.put("DeviceAndroidCount", this.getDeviceAndroidCount());
        data.put("DeviceIpadCount", this.getDeviceIpadCount());
        data.put("DeviceIphoneCount", this.getDeviceIphoneCount());
        data.put("DeviceWindowsPhoneCount", this.getDeviceWindowsPhoneCount());

        data.put("BotCount", this.getBotCount());
        data.put("BotBaiduCount", this.getBotBaiduCount());
        data.put("BotYoudaoCount", this.getBotYoudaoCount());
        data.put("BotGoogleCount", this.getBotGoogleCount());
        data.put("BotMsnCount", this.getBotMsnCount());
        data.put("BotBingCount", this.getBotBingCount());
        data.put("BotSosoCount", this.getBotSosoCount());
        data.put("BotSogouCount", this.getBotSogouCount());
        data.put("BotYahooCount", this.getBotYahooCount());

        return data;
    }

}
