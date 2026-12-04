package com.alibaba.druid;

/** 用 FastsqlColumnAmbiguousException 区分此类失败，调用方可按该类型处理异常。继承 FastsqlException。 */
public class FastsqlColumnAmbiguousException extends FastsqlException {
    public FastsqlColumnAmbiguousException() {
    }

    /** 通过父类构造入口传递 msg。 */
    public FastsqlColumnAmbiguousException(String msg) {
        super(msg);
    }
}
