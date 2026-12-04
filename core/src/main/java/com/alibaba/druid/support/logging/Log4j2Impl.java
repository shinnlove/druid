package com.alibaba.druid.support.logging;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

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
/** 接入 Log4j2Impl 所对应的日志实现，让 Druid 通过公共日志接口报告连接池与监控事件。 */
public class Log4j2Impl implements Log {
    private Logger log;

    private int errorCount;
    private int warnCount;
    private int infoCount;
    private int debugCount;

    /**
     * 初始化 Log4j2Impl，保存 log。
     *
     * @param log the Log instance to be used for logging
     * @since 0.2.21
     */
    public Log4j2Impl(Logger log) {
        this.log = log;
    }

    public Log4j2Impl(String loggerName) {
        log = LogManager.getLogger(loggerName);
    }

    /** 向调用方提供当前对象持有的 Logger，底层引用保存在 log。 */
    public Logger getLog() {
        return log;
    }

    /** 由 log.isDebugEnabled 完成返回值计算。 */
    public boolean isDebugEnabled() {
        return log.isDebugEnabled();
    }

    public void error(String s, Throwable e) {
        errorCount++;
        log.error(s, e);
    }

    public void error(String s) {
        errorCount++;
        log.error(s);
    }

    public void debug(String s) {
        debugCount++;
        log.debug(s);
    }

    public void debug(String s, Throwable e) {
        debugCount++;
        log.debug(s, e);
    }

    public void warn(String s) {
        log.warn(s);
        warnCount++;
    }

    public void warn(String s, Throwable e) {
        log.warn(s, e);
        warnCount++;
    }

    /** 读取 warnCount 计数，结果来自当前对象的 warnCount 字段。 */
    public int getWarnCount() {
        return warnCount;
    }

    /** 读取 errorCount 计数，结果来自当前对象的 errorCount 字段。 */
    public int getErrorCount() {
        return errorCount;
    }

    public void resetStat() {
        errorCount = 0;
        warnCount = 0;
        infoCount = 0;
        debugCount = 0;
    }

    /** 读取 debugCount 计数，结果来自当前对象的 debugCount 字段。 */
    public int getDebugCount() {
        return debugCount;
    }

    /** 由 log.isInfoEnabled 完成返回值计算。 */
    public boolean isInfoEnabled() {
        return log.isInfoEnabled();
    }

    public void info(String msg) {
        infoCount++;
        log.info(msg);
    }

    /** 由 log.isEnabled 完成返回值计算。 */
    public boolean isWarnEnabled() {
        return log.isEnabled(Level.WARN);
    }

    /** 由 log.isErrorEnabled 完成返回值计算。 */
    public boolean isErrorEnabled() {
        return log.isErrorEnabled();
    }

    /** 读取 infoCount 计数，结果来自当前对象的 infoCount 字段。 */
    public int getInfoCount() {
        return infoCount;
    }

    /** 由 log.toString 完成返回值计算。 */
    public String toString() {
        return log.toString();
    }

}
