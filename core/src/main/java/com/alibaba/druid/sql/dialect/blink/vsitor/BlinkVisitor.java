package com.alibaba.druid.sql.dialect.blink.vsitor;

import com.alibaba.druid.sql.dialect.blink.ast.BlinkCreateTableStatement;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 接收 blink 方言语法树的节点回调。visit 的参数类型决定具体分派，跟踪单个语法节点时可直接定位到对应重载。 */
public interface BlinkVisitor extends SQLASTVisitor {
    boolean visit(BlinkCreateTableStatement x);

    void endVisit(BlinkCreateTableStatement x);
}
