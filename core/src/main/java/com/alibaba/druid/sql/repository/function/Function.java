package com.alibaba.druid.sql.repository.function;

/** 在 SQL 元数据仓库中表示 Function。 */
public interface Function {
    FunctionType getType();

    FunctionHandler findHandler();

    FunctionHandler findHandler(String signature);
}
