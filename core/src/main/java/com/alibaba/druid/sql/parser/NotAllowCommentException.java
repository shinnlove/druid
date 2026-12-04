/*
 * Copyright 1999-2017 Alibaba Group Holding Ltd.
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
package com.alibaba.druid.sql.parser;

/** 用 NotAllowCommentException 区分此类失败，调用方可按该类型处理异常。继承 ParserException。 */
public class NotAllowCommentException extends ParserException {
    private static final long serialVersionUID = 1L;

    /** 以 "comment not allow" 委托给同类构造入口，复用其初始化逻辑。 */
    public NotAllowCommentException() {
        this("comment not allow");
    }

    /** 通过父类构造入口传递 message, e。 */
    public NotAllowCommentException(String message, Throwable e) {
        super(message, e);
    }

    /** 通过父类构造入口传递 message。 */
    public NotAllowCommentException(String message) {
        super(message);
    }

}
