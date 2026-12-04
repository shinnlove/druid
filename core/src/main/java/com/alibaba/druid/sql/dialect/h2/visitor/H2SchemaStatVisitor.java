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
package com.alibaba.druid.sql.dialect.h2.visitor;

import com.alibaba.druid.sql.repository.SchemaRepository;
import com.alibaba.druid.sql.visitor.SchemaStatVisitor;

/** 遍历 h2 方言语法树，提取涉及的表、列或条件，供模式统计使用。 */
public class H2SchemaStatVisitor extends SchemaStatVisitor implements H2ASTVisitor {
    public H2SchemaStatVisitor() {
    }

    /** 通过父类构造入口传递 repository。 */
    public H2SchemaStatVisitor(SchemaRepository repository) {
        super(repository);
    }
}
