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
package com.alibaba.druid.sql.dialect.postgresql.visitor;

import com.alibaba.druid.sql.dialect.postgresql.ast.expr.*;
import com.alibaba.druid.sql.dialect.postgresql.ast.stmt.*;
import com.alibaba.druid.sql.dialect.postgresql.ast.stmt.PGSelectQueryBlock.FetchClause;
import com.alibaba.druid.sql.dialect.postgresql.ast.stmt.PGSelectQueryBlock.ForClause;
import com.alibaba.druid.sql.visitor.SQLASTVisitorAdapter;

/** 接收 postgresql 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public class PGASTVisitorAdapter extends SQLASTVisitorAdapter implements PGASTVisitor {
    /** 离开 FetchClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(FetchClause x) {
    }

    /** 访问 FetchClause 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(FetchClause x) {
        return true;
    }

    /** 离开 ForClause 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(ForClause x) {
    }

    /** 访问 ForClause 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(ForClause x) {
        return true;
    }

    /** 离开 PGDeleteStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGDeleteStatement x) {
    }

    /** 访问 PGDeleteStatement 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(PGDeleteStatement x) {
        return true;
    }

    /** 离开 PGInsertStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGInsertStatement x) {
    }

    /** 访问 PGInsertStatement 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(PGInsertStatement x) {
        return true;
    }

    /** 离开 PGUpdateStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGUpdateStatement x) {
    }

    /** 访问 PGUpdateStatement 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(PGUpdateStatement x) {
        return true;
    }

    /** 离开 PGFunctionTableSource 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGFunctionTableSource x) {
    }

    /** 访问 PGFunctionTableSource 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(PGFunctionTableSource x) {
        return true;
    }

    /** 访问 PGTypeCastExpr 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(PGTypeCastExpr x) {
        return true;
    }

    /** 离开 PGTypeCastExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGTypeCastExpr x) {
    }

    /** 离开 PGExtractExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGExtractExpr x) {
    }

    /** 访问 PGExtractExpr 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(PGExtractExpr x) {
        return true;
    }

    /** 离开 PGBoxExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGBoxExpr x) {
    }

    /** 访问 PGBoxExpr 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(PGBoxExpr x) {
        return true;
    }

    /** 离开 PGPointExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGPointExpr x) {
    }

    /** 访问 PGPointExpr 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(PGPointExpr x) {
        return true;
    }

    /** 离开 PGMacAddrExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGMacAddrExpr x) {
    }

    /** 访问 PGMacAddrExpr 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(PGMacAddrExpr x) {
        return true;
    }

    /** 离开 PGInetExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGInetExpr x) {
    }

    /** 访问 PGInetExpr 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(PGInetExpr x) {
        return true;
    }

    /** 离开 PGCidrExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGCidrExpr x) {
    }

    /** 访问 PGCidrExpr 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(PGCidrExpr x) {
        return true;
    }

    /** 离开 PGPolygonExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGPolygonExpr x) {
    }

    /** 访问 PGPolygonExpr 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(PGPolygonExpr x) {
        return true;
    }

    /** 离开 PGCircleExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGCircleExpr x) {
    }

    /** 访问 PGCircleExpr 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(PGCircleExpr x) {
        return true;
    }

    /** 离开 PGLineSegmentsExpr 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGLineSegmentsExpr x) {
    }

    /** 访问 PGLineSegmentsExpr 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(PGLineSegmentsExpr x) {
        return true;
    }

    /** 离开 PGShowStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGShowStatement x) {
    }

    /** 访问 PGShowStatement 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(PGShowStatement x) {
        return true;
    }

    /** 离开 PGStartTransactionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGStartTransactionStatement x) {
    }

    /** 访问 PGStartTransactionStatement 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(PGStartTransactionStatement x) {
        return true;
    }
    /** 离开 PGEndTransactionStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGEndTransactionStatement x) {
    }

    /** 访问 PGEndTransactionStatement 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(PGEndTransactionStatement x) {
        return true;
    }

    /** 离开 PGConnectToStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGConnectToStatement x) {
    }

    /** 访问 PGConnectToStatement 后允许节点继续遍历其子项。 */
    @Override
    public boolean visit(PGConnectToStatement x) {
        return true;
    }

    /** 离开 PGCreateSchemaStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGCreateSchemaStatement x) {
    }

    /** 访问 PGCreateSchemaStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(PGCreateSchemaStatement x) {
        return false;
    }

    /** 离开 PGDropSchemaStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGDropSchemaStatement x) {
    }

    /** 访问 PGDropSchemaStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(PGDropSchemaStatement x) {
        return false;
    }

    /** 离开 PGAlterSchemaStatement 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    @Override
    public void endVisit(PGAlterSchemaStatement x) {
    }

    /** 访问 PGAlterSchemaStatement 后结束本层的自动下钻。 */
    @Override
    public boolean visit(PGAlterSchemaStatement x) {
        return false;
    }

}
