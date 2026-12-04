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
package com.alibaba.druid.sql.dialect.mysql.ast;

import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** mysql 方言的 INDEX HINT 语法节点，保存选项、indexList 列表。 */
public abstract class MySqlIndexHintImpl extends MySqlObjectImpl implements MySqlIndexHint {
    private Option option;

    private List<SQLName> indexList = new ArrayList<SQLName>();

    @Override
    public abstract void accept0(MySqlASTVisitor visitor);

    /** 读取选项，结果来自当前对象的 option 字段。 */
    public Option getOption() {
        return option;
    }

    /** 更新选项，后续读取使用当前字段 option。 */
    public void setOption(Option option) {
        this.option = option;
    }

    /** 返回对象持有的 indexList 集合，调用方取得的是同一个容器引用。 */
    public List<SQLName> getIndexList() {
        return indexList;
    }

    /** 更新 indexList 列表，后续读取使用当前字段 indexList。 */
    public void setIndexList(List<SQLName> indexList) {
        this.indexList = indexList;
    }

    public abstract MySqlIndexHintImpl clone();

    /** 将当前节点内容复制到目标对象，名称节点使用各自的 clone 复制。 */
    public void cloneTo(MySqlIndexHintImpl x) {
        x.option = option;
        for (SQLName name : indexList) {
            SQLName name2 = name.clone();
            name2.setParent(x);
            x.indexList.add(name2);
        }
    }

    /** 比较节点时使用 getOption、getIndexList 列表。 */
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MySqlIndexHintImpl)) {
            return false;
        }
        MySqlIndexHintImpl that = (MySqlIndexHintImpl) o;
        return getOption() == that.getOption() && Objects.equals(getIndexList(), that.getIndexList());
    }

    /** 由 Objects.hash 完成返回值计算。 */
    @Override
    public int hashCode() {
        return Objects.hash(getOption(), getIndexList());
    }
}
