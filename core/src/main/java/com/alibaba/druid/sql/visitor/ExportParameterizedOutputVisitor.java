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
package com.alibaba.druid.sql.visitor;

import java.util.ArrayList;
import java.util.List;

/** 将通用 SQL 语法树输出为 SQL。visit 重载按节点类型选取关键字、子句顺序和标点，调用方可以沿具体节点跟踪输出。 */
public class ExportParameterizedOutputVisitor extends SQLASTOutputVisitor implements ExportParameterVisitor {
    /**
     * true= if require parameterized sql output
     */
    private final boolean requireParameterizedOutput;

    /** 初始化 ExportParameterizedOutputVisitor，保存参数列表、requireParameterizedOutput。 */
    public ExportParameterizedOutputVisitor(final List<Object> parameters,
                                            final StringBuilder appender,
                                            final boolean wantParameterizedOutput) {
        super(appender, true);
        this.parameters = parameters;
        this.requireParameterizedOutput = wantParameterizedOutput;
    }

    /** 以 new ArrayList&lt;Object&gt;() 委托给同类构造入口，复用其初始化逻辑。 */
    public ExportParameterizedOutputVisitor() {
        this(new ArrayList<Object>());
    }

    /** 以 parameters, new StringBuilder(), false 委托给同类构造入口，复用其初始化逻辑。 */
    public ExportParameterizedOutputVisitor(final List<Object> parameters) {
        this(parameters, new StringBuilder(), false);
    }

    /** 以 new ArrayList&lt;Object&gt;(), appender, true 委托给同类构造入口，复用其初始化逻辑。 */
    public ExportParameterizedOutputVisitor(final StringBuilder appender) {
        this(new ArrayList<Object>(), appender, true);
    }

    /** 返回对象持有的 parameters 集合，调用方取得的是同一个容器引用。 */
    public List<Object> getParameters() {
        return parameters;
    }
}
