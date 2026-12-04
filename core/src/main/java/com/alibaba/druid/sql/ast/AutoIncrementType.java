package com.alibaba.druid.sql.ast;

/** 列举通用 SQL 节点的 AutoIncrementType 取值，包括 GROUP、SIMPLE、SIMPLE_CACHE 等。 */
public enum AutoIncrementType {
    GROUP("GROUP"), SIMPLE("SIMPLE"),
    SIMPLE_CACHE("SIMPLE WITH CACHE"), TIME("TIME");

    private final String keyword;

    /** 读取保存在 this.keyword 的 String 值。 */
    public String getKeyword() {
        return this.keyword;
    }

    /** 初始化 AutoIncrementType，保存 keyword。 */
    private AutoIncrementType(String keyword) {
        this.keyword = keyword;
    }

}
