package com.alibaba.druid.sql.dialect.teradata.visitor;

import com.alibaba.druid.sql.dialect.teradata.ast.TDDateDataType;
import com.alibaba.druid.sql.dialect.teradata.ast.TDNormalize;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 接收 teradata 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface TDASTVisitor extends SQLASTVisitor {
    /** 访问 TDNormalize 后允许节点继续遍历其子项。 */
    default boolean visit(TDNormalize x) {
        return true;
    }
    /** 离开 TDNormalize 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(TDNormalize x) {}
    /** 访问 TDDateDataType 后允许节点继续遍历其子项。 */
    default boolean visit(TDDateDataType x) {
        return true;
    }
    /** 离开 TDDateDataType 时使用默认的空回调。该节点的具体处理可以放在 visit 或子类重载中。 */
    default void endVisit(TDDateDataType x) {}
}
