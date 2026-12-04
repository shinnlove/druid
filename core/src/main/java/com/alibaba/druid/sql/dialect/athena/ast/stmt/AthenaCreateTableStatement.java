package com.alibaba.druid.sql.dialect.athena.ast.stmt;

import com.alibaba.druid.sql.ast.SQLObject;
import com.alibaba.druid.sql.dialect.athena.ast.AthenaObject;
import com.alibaba.druid.sql.dialect.athena.visitor.AthenaASTVisitor;
import com.alibaba.druid.sql.dialect.presto.ast.stmt.PrestoCreateTableStatement;

import java.util.LinkedHashMap;
import java.util.Map;

/** athena 方言的 CREATE TABLE 语句节点，保存 serdeProperties。 */
public class AthenaCreateTableStatement extends PrestoCreateTableStatement implements AthenaObject {
    protected Map<String, SQLObject> serdeProperties = new LinkedHashMap<String, SQLObject>();

    /** 将当前 AthenaCreateTableStatement 交给 AthenaASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(AthenaASTVisitor visitor) {
        if (visitor.visit(this)) {
            visitor.endVisit(this);
        }
    }

    /** 返回对象持有的 serdeProperties 映射，调用方取得的是同一个容器引用。 */
    public Map<String, SQLObject> getSerdeProperties() {
        return serdeProperties;
    }
}
