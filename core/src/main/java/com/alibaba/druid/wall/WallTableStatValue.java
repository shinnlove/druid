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

import java.util.LinkedHashMap;
import java.util.Map;

/** WallTableStatValue 将名称节点、selectCount 计数、selectIntoCount 计数、insertCount 计数等保存在同一对象中，供相应的统计、配置或结果读取入口使用。 */
@MTable(name = "druid_wall_table")
public class WallTableStatValue {
    @MField(aggregate = AggregateType.None)
    private String name;

    @MField(aggregate = AggregateType.Sum)
    private long selectCount;

    @MField(aggregate = AggregateType.Sum)
    private long selectIntoCount;

    @MField(aggregate = AggregateType.Sum)
    private long insertCount;

    @MField(aggregate = AggregateType.Sum)
    private long updateCount;

    @MField(aggregate = AggregateType.Sum)
    private long deleteCount;

    @MField(aggregate = AggregateType.Sum)
    private long truncateCount;

    @MField(aggregate = AggregateType.Sum)
    private long createCount;

    @MField(aggregate = AggregateType.Sum)
    private long alterCount;

    @MField(aggregate = AggregateType.Sum)
    private long dropCount;

    @MField(aggregate = AggregateType.Sum)
    private long replaceCount;

    @MField(aggregate = AggregateType.Sum)
    private long deleteDataCount;

    @MField(aggregate = AggregateType.Sum)
    private long updateDataCount;

    @MField(aggregate = AggregateType.Sum)
    private long insertDataCount;

    @MField(aggregate = AggregateType.Sum)
    private long fetchRowCount;

    @MField(name = "f1", aggregate = AggregateType.Sum)
    protected long fetchRowCount_0_1;

    @MField(name = "f10", aggregate = AggregateType.Sum)
    protected long fetchRowCount_1_10;

    @MField(name = "f100", aggregate = AggregateType.Sum)
    protected long fetchRowCount_10_100;

    @MField(name = "f1000", aggregate = AggregateType.Sum)
    protected int fetchRowCount_100_1000;

    @MField(name = "f10000", aggregate = AggregateType.Sum)
    protected int fetchRowCount_1000_10000;

    @MField(name = "fmore", aggregate = AggregateType.Sum)
    protected int fetchRowCount_10000_more;

    @MField(name = "u1", aggregate = AggregateType.Sum)
    protected long updateDataCount_0_1;

    @MField(name = "u10", aggregate = AggregateType.Sum)
    protected long updateDataCount_1_10;

    @MField(name = "u100", aggregate = AggregateType.Sum)
    protected long updateDataCount_10_100;

    @MField(name = "u1000", aggregate = AggregateType.Sum)
    protected int updateDataCount_100_1000;

    @MField(name = "u10000", aggregate = AggregateType.Sum)
    protected int updateDataCount_1000_10000;

    @MField(name = "umore", aggregate = AggregateType.Sum)
    protected int updateDataCount_10000_more;

    @MField(name = "del_1", aggregate = AggregateType.Sum)
    protected long deleteDataCount_0_1;

    @MField(name = "del_10", aggregate = AggregateType.Sum)
    protected long deleteDataCount_1_10;

    @MField(name = "del_100", aggregate = AggregateType.Sum)
    protected long deleteDataCount_10_100;

    @MField(name = "del_1000", aggregate = AggregateType.Sum)
    protected int deleteDataCount_100_1000;

    @MField(name = "del_10000", aggregate = AggregateType.Sum)
    protected int deleteDataCount_1000_10000;

    @MField(name = "del_more", aggregate = AggregateType.Sum)
    protected int deleteDataCount_10000_more;

    /** 本方法向 toMap 等本类调用点返回 long[]。 */
    public long[] getDeleteDataHistogram() {
        return new long[]{deleteDataCount_0_1, //
                deleteDataCount_1_10, //
                deleteDataCount_10_100, //
                deleteDataCount_100_1000, //
                deleteDataCount_1000_10000, //
                deleteDataCount_10000_more, //
        };
    }

    /** 以 null 委托给同类构造入口，复用其初始化逻辑。 */
    public WallTableStatValue() {
        this(null);
    }

    /** 初始化 WallTableStatValue，保存名称节点。 */
    public WallTableStatValue(String name) {
        this.name = name;
    }

    /** 本方法向 toMap 等本类调用点返回 long[]。 */
    public long[] getFetchRowHistogram() {
        return new long[]{fetchRowCount_0_1, //
                fetchRowCount_1_10, //
                fetchRowCount_10_100, //
                fetchRowCount_100_1000, //
                fetchRowCount_1000_10000, //
                fetchRowCount_10000_more, //
        };
    }

    public long getTotalExecuteCount() {
        return selectCount //
                + selectIntoCount //
                + insertCount //
                + updateCount //
                + deleteCount //
                + truncateCount //
                + createCount //
                + dropCount //
                + replaceCount;
    }

    /** 读取名称节点，结果来自当前对象的 name 字段。 */
    public String getName() {
        return name;
    }

    /** 更新名称节点，后续读取使用当前字段 name。 */
    public void setName(String name) {
        this.name = name;
    }

    /** 读取 selectCount 计数，结果来自当前对象的 selectCount 字段。 */
    public long getSelectCount() {
        return selectCount;
    }

    /** 更新 selectCount 计数，后续读取使用当前字段 selectCount。 */
    public void setSelectCount(long selectCount) {
        this.selectCount = selectCount;
    }

    /** 读取 selectIntoCount 计数，结果来自当前对象的 selectIntoCount 字段。 */
    public long getSelectIntoCount() {
        return selectIntoCount;
    }

    /** 更新 selectIntoCount 计数，后续读取使用当前字段 selectIntoCount。 */
    public void setSelectIntoCount(long selectIntoCount) {
        this.selectIntoCount = selectIntoCount;
    }

    /** 读取 insertCount 计数，结果来自当前对象的 insertCount 字段。 */
    public long getInsertCount() {
        return insertCount;
    }

    /** 更新 insertCount 计数，后续读取使用当前字段 insertCount。 */
    public void setInsertCount(long insertCount) {
        this.insertCount = insertCount;
    }

    /** 读取更新行数，结果来自当前对象的 updateCount 字段。 */
    public long getUpdateCount() {
        return updateCount;
    }

    /** 更新更新行数，后续读取使用当前字段 updateCount。 */
    public void setUpdateCount(long updateCount) {
        this.updateCount = updateCount;
    }

    /** 读取 deleteCount 计数，结果来自当前对象的 deleteCount 字段。 */
    public long getDeleteCount() {
        return deleteCount;
    }

    /** 更新 deleteCount 计数，后续读取使用当前字段 deleteCount。 */
    public void setDeleteCount(long deleteCount) {
        this.deleteCount = deleteCount;
    }

    /** 读取 truncateCount 计数，结果来自当前对象的 truncateCount 字段。 */
    public long getTruncateCount() {
        return truncateCount;
    }

    /** 更新 truncateCount 计数，后续读取使用当前字段 truncateCount。 */
    public void setTruncateCount(long truncateCount) {
        this.truncateCount = truncateCount;
    }

    /** 读取 createCount 计数，结果来自当前对象的 createCount 字段。 */
    public long getCreateCount() {
        return createCount;
    }

    /** 更新 createCount 计数，后续读取使用当前字段 createCount。 */
    public void setCreateCount(long createCount) {
        this.createCount = createCount;
    }

    /** 读取 alterCount 计数，结果来自当前对象的 alterCount 字段。 */
    public long getAlterCount() {
        return alterCount;
    }

    /** 更新 alterCount 计数，后续读取使用当前字段 alterCount。 */
    public void setAlterCount(long alterCount) {
        this.alterCount = alterCount;
    }

    /** 读取 dropCount 计数，结果来自当前对象的 dropCount 字段。 */
    public long getDropCount() {
        return dropCount;
    }

    /** 更新 dropCount 计数，后续读取使用当前字段 dropCount。 */
    public void setDropCount(long dropCount) {
        this.dropCount = dropCount;
    }

    /** 读取 replaceCount 计数，结果来自当前对象的 replaceCount 字段。 */
    public long getReplaceCount() {
        return replaceCount;
    }

    /** 更新 replaceCount 计数，后续读取使用当前字段 replaceCount。 */
    public void setReplaceCount(long replaceCount) {
        this.replaceCount = replaceCount;
    }

    /** 读取 deleteDataCount 计数，结果来自当前对象的 deleteDataCount 字段。 */
    public long getDeleteDataCount() {
        return deleteDataCount;
    }

    /** 更新 deleteDataCount 计数，后续读取使用当前字段 deleteDataCount。 */
    public void setDeleteDataCount(long deleteDataCount) {
        this.deleteDataCount = deleteDataCount;
    }

    /** 读取 updateDataCount 计数，结果来自当前对象的 updateDataCount 字段。 */
    public long getUpdateDataCount() {
        return updateDataCount;
    }

    /** 本方法向 toMap 等本类调用点返回 long[]。 */
    public long[] getUpdateDataHistogram() {
        return new long[]{updateDataCount_0_1, //
                updateDataCount_1_10, //
                updateDataCount_10_100, //
                updateDataCount_100_1000, //
                updateDataCount_1000_10000, //
                updateDataCount_10000_more, //
        };
    }

    /** 更新 updateDataCount 计数，后续读取使用当前字段 updateDataCount。 */
    public void setUpdateDataCount(long updateDataCount) {
        this.updateDataCount = updateDataCount;
    }

    /** 读取 insertDataCount 计数，结果来自当前对象的 insertDataCount 字段。 */
    public long getInsertDataCount() {
        return insertDataCount;
    }

    /** 更新 insertDataCount 计数，后续读取使用当前字段 insertDataCount。 */
    public void setInsertDataCount(long insertDataCount) {
        this.insertDataCount = insertDataCount;
    }

    /** 读取实际读取行数，结果来自当前对象的 fetchRowCount 字段。 */
    public long getFetchRowCount() {
        return fetchRowCount;
    }

    /** 更新实际读取行数，后续读取使用当前字段 fetchRowCount。 */
    public void setFetchRowCount(long fetchRowCount) {
        this.fetchRowCount = fetchRowCount;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        toMap(map);
        return map;
    }

    public Map<String, Object> toMap(Map<String, Object> map) {
        map.put("name", name);

        if (selectCount > 0) {
            map.put("selectCount", selectCount);
        }
        if (deleteCount > 0) {
            map.put("deleteCount", deleteCount);
        }
        if (insertCount > 0) {
            map.put("insertCount", insertCount);
        }
        if (updateCount > 0) {
            map.put("updateCount", updateCount);
        }
        if (alterCount > 0) {
            map.put("alterCount", alterCount);
        }
        if (dropCount > 0) {
            map.put("dropCount", dropCount);
        }
        if (createCount > 0) {
            map.put("createCount", createCount);
        }
        if (truncateCount > 0) {
            map.put("truncateCount", truncateCount);
        }
        if (replaceCount > 0) {
            map.put("replaceCount", replaceCount);
        }
        if (deleteDataCount > 0) {
            map.put("deleteDataCount", deleteDataCount);
            map.put("deleteDataCountHistogram", getDeleteDataHistogram());
        }
        if (fetchRowCount > 0) {
            map.put("fetchRowCount", fetchRowCount);
            map.put("fetchRowCountHistogram", getFetchRowHistogram());
        }
        if (updateDataCount > 0) {
            map.put("updateDataCount", updateDataCount);
            map.put("updateDataCountHistogram", getUpdateDataHistogram());
        }
        return map;
    }
}
