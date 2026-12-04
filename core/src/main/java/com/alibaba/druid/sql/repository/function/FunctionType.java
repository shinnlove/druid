package com.alibaba.druid.sql.repository.function;

/** 在 SQL 元数据仓库中表示 FunctionType。 */
public enum FunctionType {
    Scalar,
    Aggregate,
    Window
}
