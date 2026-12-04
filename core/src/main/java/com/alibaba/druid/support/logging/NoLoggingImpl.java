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
package com.alibaba.druid.support.logging;

/** 接入 NoLoggingImpl 所对应的日志实现，让 Druid 通过公共日志接口报告连接池与监控事件。 */
public class NoLoggingImpl implements Log {
    private int infoCount;
    private int errorCount;
    private int warnCount;
    private int debugCount;
    private String loggerName;

    private boolean debugEnable;
    private boolean infoEnable = true;
    private boolean warnEnable = true;
    private boolean errorEnable = true;

    /** 初始化 NoLoggingImpl，保存 loggerName。 */
    public NoLoggingImpl(String loggerName) {
        this.loggerName = loggerName;
    }

    /** 读取保存在 this.loggerName 的 String 值。 */
    public String getLoggerName() {
        return this.loggerName;
    }

    /** 读取 debugEnable 开关，结果来自当前对象的 debugEnable 字段。 */
    public boolean isDebugEnabled() {
        return debugEnable;
    }

    public void error(String s, Throwable e) {
        if (!errorEnable) {
            return;
        }

        error(s);

        if (e != null) {
            e.printStackTrace();
        }
    }

    public void error(String s) {
        errorCount++;
        if (s != null) {
            System.err.println(loggerName + " : " + s);
        }
    }

    public void debug(String s) {
        debugCount++;
    }

    public void debug(String s, Throwable e) {
        debugCount++;
    }

    public void warn(String s) {
        warnCount++;
    }

    @Override
    public void warn(String s, Throwable e) {
        warnCount++;
    }

    /** 读取 errorCount 计数，结果来自当前对象的 errorCount 字段。 */
    public int getErrorCount() {
        return errorCount;
    }

    /** 读取 warnCount 计数，结果来自当前对象的 warnCount 字段。 */
    @Override
    public int getWarnCount() {
        return warnCount;
    }

    @Override
    public void resetStat() {
        errorCount = 0;
        warnCount = 0;
        infoCount = 0;
        debugCount = 0;
    }

    /** 读取 infoEnable 开关，结果来自当前对象的 infoEnable 字段。 */
    @Override
    public boolean isInfoEnabled() {
        return infoEnable;
    }

    @Override
    public void info(String s) {
        infoCount++;
    }

    /** 读取 warnEnable 开关，结果来自当前对象的 warnEnable 字段。 */
    @Override
    public boolean isWarnEnabled() {
        return warnEnable;
    }

    /** 读取 infoCount 计数，结果来自当前对象的 infoCount 字段。 */
    public int getInfoCount() {
        return infoCount;
    }

    /** 读取 debugCount 计数，结果来自当前对象的 debugCount 字段。 */
    public int getDebugCount() {
        return debugCount;
    }

    /** 读取 errorEnable 开关，结果来自当前对象的 errorEnable 字段。 */
    public boolean isErrorEnabled() {
        return errorEnable;
    }

    /** 更新 errorEnable 开关，后续读取使用当前字段 errorEnable。 */
    public void setErrorEnabled(boolean value) {
        this.errorEnable = value;
    }
}
