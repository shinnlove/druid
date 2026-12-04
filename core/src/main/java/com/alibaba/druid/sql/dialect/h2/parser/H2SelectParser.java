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
package com.alibaba.druid.sql.dialect.h2.parser;

import com.alibaba.druid.sql.parser.SQLExprParser;
import com.alibaba.druid.sql.parser.SQLSelectListCache;
import com.alibaba.druid.sql.parser.SQLSelectParser;

/** 从词法输入构建 h2 方言的查询节点。实现继承 SQLSelectParser，重点读方言覆盖的解析入口。 */
public class H2SelectParser extends SQLSelectParser {
    /** 通过父类构造入口传递 exprParser。 */
    public H2SelectParser(SQLExprParser exprParser) {
        super(exprParser);
    }

    /** 通过父类构造入口传递 exprParser, selectListCache。 */
    public H2SelectParser(SQLExprParser exprParser, SQLSelectListCache selectListCache) {
        super(exprParser, selectListCache);
    }

    /** 以 new H2ExprParser(sql) 委托给同类构造入口，复用其初始化逻辑。 */
    public H2SelectParser(String sql) {
        this(new H2ExprParser(sql));
    }

    /** 构造 SQLExprParser 时会创建 H2ExprParser。 */
    protected SQLExprParser createExprParser() {
        return new H2ExprParser(lexer);
    }
}
