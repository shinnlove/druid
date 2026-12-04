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

import com.alibaba.druid.support.monitor.annotation.AggregateType;
import com.alibaba.druid.support.monitor.annotation.MField;
import com.alibaba.druid.support.monitor.annotation.MTable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** WallProviderStatValue 将名称节点、checkCount 计数、hardCheckCount 计数、violationCount 计数等保存在同一对象中，供相应的统计、配置或结果读取入口使用。 */
@MTable(name = "druid_wall")
public class WallProviderStatValue {
    @MField(aggregate = AggregateType.None)
    private String name;

    @MField(aggregate = AggregateType.Sum)
    private long checkCount;
    @MField(aggregate = AggregateType.Sum)
    private long hardCheckCount;
    @MField(aggregate = AggregateType.Sum)
    private long violationCount;
    @MField(aggregate = AggregateType.Sum)
    private long whiteListHitCount;
    @MField(aggregate = AggregateType.Sum)
    private long blackListHitCount;
    @MField(aggregate = AggregateType.Sum)
    private long syntaxErrorCount;
    @MField(aggregate = AggregateType.Sum)
    private long violationEffectRowCount;

    private final List<WallTableStatValue> tables = new ArrayList<WallTableStatValue>();
    private final List<WallFunctionStatValue> functions = new ArrayList<WallFunctionStatValue>();

    private final List<WallSqlStatValue> whiteList = new ArrayList<WallSqlStatValue>();
    private final List<WallSqlStatValue> blackList = new ArrayList<WallSqlStatValue>();

    public WallProviderStatValue() {
    }

    /** 读取名称节点，结果来自当前对象的 name 字段。 */
    public String getName() {
        return name;
    }

    /** 更新名称节点，后续读取使用当前字段 name。 */
    public void setName(String name) {
        this.name = name;
    }

    /** 读取 checkCount 计数，结果来自当前对象的 checkCount 字段。 */
    public long getCheckCount() {
        return checkCount;
    }

    /** 更新 checkCount 计数，后续读取使用当前字段 checkCount。 */
    public void setCheckCount(long checkCount) {
        this.checkCount = checkCount;
    }

    /** 读取 hardCheckCount 计数，结果来自当前对象的 hardCheckCount 字段。 */
    public long getHardCheckCount() {
        return hardCheckCount;
    }

    /** 更新 hardCheckCount 计数，后续读取使用当前字段 hardCheckCount。 */
    public void setHardCheckCount(long hardCheckCount) {
        this.hardCheckCount = hardCheckCount;
    }

    /** 读取 violationCount 计数，结果来自当前对象的 violationCount 字段。 */
    public long getViolationCount() {
        return violationCount;
    }

    /** 更新 violationCount 计数，后续读取使用当前字段 violationCount。 */
    public void setViolationCount(long violationCount) {
        this.violationCount = violationCount;
    }

    /** 读取 whiteListHitCount 计数，结果来自当前对象的 whiteListHitCount 字段。 */
    public long getWhiteListHitCount() {
        return whiteListHitCount;
    }

    /** 更新 whiteListHitCount 计数，后续读取使用当前字段 whiteListHitCount。 */
    public void setWhiteListHitCount(long whiteListHitCount) {
        this.whiteListHitCount = whiteListHitCount;
    }

    /** 读取 blackListHitCount 计数，结果来自当前对象的 blackListHitCount 字段。 */
    public long getBlackListHitCount() {
        return blackListHitCount;
    }

    /** 更新 blackListHitCount 计数，后续读取使用当前字段 blackListHitCount。 */
    public void setBlackListHitCount(long blackListHitCount) {
        this.blackListHitCount = blackListHitCount;
    }

    /** 读取 syntaxErrorCount 计数，结果来自当前对象的 syntaxErrorCount 字段。 */
    public long getSyntaxErrorCount() {
        return syntaxErrorCount;
    }

    /** 更新 syntaxErrorCount 计数，后续读取使用当前字段 syntaxErrorCount。 */
    public void setSyntaxErrorCount(long syntaxErrorCount) {
        this.syntaxErrorCount = syntaxErrorCount;
    }

    /** 读取 violationEffectRowCount 计数，结果来自当前对象的 violationEffectRowCount 字段。 */
    public long getViolationEffectRowCount() {
        return violationEffectRowCount;
    }

    /** 更新 violationEffectRowCount 计数，后续读取使用当前字段 violationEffectRowCount。 */
    public void setViolationEffectRowCount(long violationEffectRowCount) {
        this.violationEffectRowCount = violationEffectRowCount;
    }

    /** 返回对象持有的 tables 集合，调用方取得的是同一个容器引用。 */
    public List<WallTableStatValue> getTables() {
        return tables;
    }

    /** 返回对象持有的 functions 集合，调用方取得的是同一个容器引用。 */
    public List<WallFunctionStatValue> getFunctions() {
        return functions;
    }

    /** 返回对象持有的 whiteList 集合，调用方取得的是同一个容器引用。 */
    public List<WallSqlStatValue> getWhiteList() {
        return whiteList;
    }

    /** 返回对象持有的 blackList 集合，调用方取得的是同一个容器引用。 */
    public List<WallSqlStatValue> getBlackList() {
        return blackList;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> info = new LinkedHashMap<String, Object>();

        info.put("checkCount", this.getCheckCount());
        info.put("hardCheckCount", this.getHardCheckCount());
        info.put("violationCount", this.getViolationCount());
        info.put("violationEffectRowCount", this.getViolationEffectRowCount());
        info.put("blackListHitCount", this.getBlackListHitCount());
        info.put("blackListSize", this.getBlackList().size());
        info.put("whiteListHitCount", this.getWhiteListHitCount());
        info.put("whiteListSize", this.getWhiteList().size());
        info.put("syntaxErrorCount", this.getSyntaxErrorCount());

        {
            List<Map<String, Object>> tables = new ArrayList<Map<String, Object>>(this.tables.size());
            for (WallTableStatValue tableStatValue : this.tables) {
                Map<String, Object> statMap = tableStatValue.toMap();
                tables.add(statMap);
            }
            info.put("tables", tables);
        }

        {
            List<Map<String, Object>> functions = new ArrayList<Map<String, Object>>();
            for (WallFunctionStatValue funStatValue : this.functions) {
                Map<String, Object> statMap = funStatValue.toMap();
                functions.add(statMap);
            }
            info.put("functions", functions);
        }

        {
            List<Map<String, Object>> blackList = new ArrayList<Map<String, Object>>(this.blackList.size());
            for (WallSqlStatValue sqlStatValue : this.blackList) {
                blackList.add(sqlStatValue.toMap());
            }
            info.put("blackList", blackList);
        }

        {
            List<Map<String, Object>> whiteList = new ArrayList<Map<String, Object>>(this.whiteList.size());
            for (WallSqlStatValue sqlStatValue : this.whiteList) {
                whiteList.add(sqlStatValue.toMap());
            }
            info.put("whiteList", whiteList);
        }

        return info;
    }
}
