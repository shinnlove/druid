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
package com.alibaba.druid.sql.dialect.phoenix.parser;

import com.alibaba.druid.sql.parser.Lexer;
import com.alibaba.druid.sql.parser.SQLExprParser;
import com.alibaba.druid.sql.parser.SQLParserFeature;

/**
 * 从词法输入构建 phoenix 方言的表达式节点。实现继承 SQLExprParser，重点读方言覆盖的解析入口。
 *
 * Created by wenshao on 16/9/13.
 */
public class PhoenixExprParser extends SQLExprParser {
    public PhoenixExprParser(String sql, SQLParserFeature... features) {
        this(new PhoenixLexer(sql, features));
        this.lexer.nextToken();
    }

    /** 通过父类构造入口传递 lexer。 */
    public PhoenixExprParser(Lexer lexer) {
        super(lexer);
    }
}
