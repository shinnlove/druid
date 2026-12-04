package com.alibaba.druid.wall;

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
/** WallSqlTableStat 将 selectCount 计数、selectIntoCount 计数、insertCount 计数、更新行数等保存在同一对象中，供相应的统计、配置或结果读取入口使用。 */
public class WallSqlTableStat {
    private int selectCount;
    private int selectIntoCount;
    private int insertCount;
    private int updateCount;
    private int deleteCount;
    private int truncateCount;
    private int createCount;
    private int alterCount;
    private int dropCount;
    private int replaceCount;
    private int showCount;

    private String sample;

    public String getSample() {
        return sample;
    }

    /** 将 sample 文本写入当前 WallSqlTableStat 实例。 */
    public void setSample(String sample) {
        this.sample = sample;
    }

    /** 读取 replaceCount 计数，结果来自当前对象的 replaceCount 字段。 */
    public int getReplaceCount() {
        return replaceCount;
    }

    /** 累计 replaceCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public int incrementReplaceCount() {
        return replaceCount++;
    }

    /** 累计 replaceCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public void addReplaceCount(int value) {
        this.replaceCount += value;
    }

    /** 读取 selectCount 计数，结果来自当前对象的 selectCount 字段。 */
    public int getSelectCount() {
        return selectCount;
    }

    /** 累计 selectCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public void incrementSelectCount() {
        this.selectCount++;
    }

    /** 累计 selectCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public void addSelectCount(int value) {
        this.selectCount += value;
    }

    /** 读取 selectIntoCount 计数，结果来自当前对象的 selectIntoCount 字段。 */
    public int getSelectIntoCount() {
        return selectIntoCount;
    }

    /** 累计 selectIntoCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public void incrementSelectIntoCount() {
        this.selectIntoCount++;
    }

    /** 累计 selectIntoCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public void addSelectIntoCount(int value) {
        this.selectIntoCount += value;
    }

    /** 读取 insertCount 计数，结果来自当前对象的 insertCount 字段。 */
    public int getInsertCount() {
        return insertCount;
    }

    /** 累计 insertCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public void incrementInsertCount() {
        this.insertCount++;
    }

    /** 累计 insertCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public void addInsertCount(int value) {
        this.insertCount += value;
    }

    /** 读取更新行数，结果来自当前对象的 updateCount 字段。 */
    public int getUpdateCount() {
        return updateCount;
    }

    /** 累计更新行数，更新 WallSqlTableStat 上的本次统计。 */
    public void incrementUpdateCount() {
        this.updateCount++;
    }

    /** 累计 deleteCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public void addUpdateCount(int value) {
        this.deleteCount += value;
    }

    /** 读取 deleteCount 计数，结果来自当前对象的 deleteCount 字段。 */
    public int getDeleteCount() {
        return deleteCount;
    }

    /** 累计 deleteCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public void incrementDeleteCount() {
        this.deleteCount++;
    }

    /** 累计 deleteCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public void addDeleteCount(int value) {
        this.deleteCount += value;
    }

    /** 读取 truncateCount 计数，结果来自当前对象的 truncateCount 字段。 */
    public int getTruncateCount() {
        return truncateCount;
    }

    /** 累计 truncateCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public void incrementTruncateCount() {
        this.truncateCount++;
    }

    /** 累计 truncateCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public void addTruncateCount(int value) {
        this.truncateCount += value;
    }

    /** 读取 createCount 计数，结果来自当前对象的 createCount 字段。 */
    public int getCreateCount() {
        return createCount;
    }

    /** 累计 createCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public void incrementCreateCount() {
        this.createCount++;
    }

    /** 累计 createCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public void addCreateCount(int value) {
        this.createCount += value;
    }

    /** 读取 alterCount 计数，结果来自当前对象的 alterCount 字段。 */
    public int getAlterCount() {
        return alterCount;
    }

    /** 累计 alterCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public void incrementAlterCount() {
        this.alterCount++;
    }

    /** 累计 alterCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public void addAlterCount(int value) {
        this.alterCount += value;
    }

    /** 读取 dropCount 计数，结果来自当前对象的 dropCount 字段。 */
    public int getDropCount() {
        return dropCount;
    }

    /** 累计 dropCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public void incrementDropCount() {
        this.dropCount++;
    }

    /** 累计 dropCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public void addDropCount(int value) {
        this.dropCount += value;
    }

    /** 读取 showCount 计数，结果来自当前对象的 showCount 字段。 */
    public int getShowCount() {
        return showCount;
    }

    /** 累计 showCount 计数，更新 WallSqlTableStat 上的本次统计。 */
    public void incrementShowCount() {
        this.showCount++;
    }
}
