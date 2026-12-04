package com.alibaba.druid.sql.dialect.teradata.ast;

import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.dialect.teradata.visitor.TDASTVisitor;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** teradata 方言语法树中的 TDObject 契约，调用方可通过 accept、accept0 操作相应节点。 */
public interface TDObject extends SQLObject {
  /** 按 TDASTVisitor 等对象类型分派，相关处理可继续读 accept0。 */
  @Override
  default void accept(SQLASTVisitor v) {
    if (v instanceof TDASTVisitor) {
      accept0((TDASTVisitor) v);
    }
  }

  void accept0(TDASTVisitor visitor);
}
