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
package com.alibaba.druid;

/** 用 DruidRuntimeException 区分此类失败，调用方可按该类型处理异常。继承 RuntimeException。 */
public class DruidRuntimeException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public DruidRuntimeException() {
        super();
    }

    /** 通过父类构造入口传递 message, cause。 */
    public DruidRuntimeException(String message, Throwable cause) {
        super(message, cause);
    }

    /** 通过父类构造入口传递 message。 */
    public DruidRuntimeException(String message) {
        super(message);
    }

    /** 通过父类构造入口传递 cause。 */
    public DruidRuntimeException(Throwable cause) {
        super(cause);
    }

}
