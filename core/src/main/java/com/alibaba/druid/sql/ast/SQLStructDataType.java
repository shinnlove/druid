package com.alibaba.druid.sql.ast;

import com.alibaba.druid.DbType;
import com.alibaba.druid.sql.ast.statement.SQLAssignItem;
import com.alibaba.druid.sql.ast.statement.SQLColumnConstraint;
import com.alibaba.druid.sql.visitor.SQLASTVisitor;
import com.alibaba.druid.util.FnvHash;

import java.sql.Types;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 通用 SQL 的 STRUCT DATA TYPE 语法节点，保存数据库方言、字段清单。 */
public class SQLStructDataType extends SQLObjectImpl implements SQLDataType {
    private DbType dbType;
    private List<Field> fields = new ArrayList<Field>();

    public SQLStructDataType() {
    }

    /** 初始化 SQLStructDataType，保存数据库方言。 */
    public SQLStructDataType(DbType dbType) {
        this.dbType = dbType;
    }

    @Override
    public String getName() {
        return "STRUCT";
    }

    /** 根据输入计算 64 位哈希，可供后续标识比较使用。 */
    @Override
    public long nameHashCode64() {
        return FnvHash.Constants.STRUCT;
    }

    /** 此实现没有提供该操作，调用 setName 会抛出 UnsupportedOperationException。 */
    @Override
    public void setName(String name) {
        throw new UnsupportedOperationException();
    }

    /** 由 Collections.emptyList 完成返回值计算。 */
    @Override
    public List<SQLExpr> getArguments() {
        return Collections.emptyList();
    }

    @Override
    public Boolean getWithTimeZone() {
        return null;
    }

    /** 此实现没有提供该操作，调用 setWithTimeZone 会抛出 UnsupportedOperationException。 */
    @Override
    public void setWithTimeZone(Boolean value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean isWithLocalTimeZone() {
        return false;
    }

    /** 此实现没有提供该操作，调用 setWithLocalTimeZone 会抛出 UnsupportedOperationException。 */
    @Override
    public void setWithLocalTimeZone(boolean value) {
        throw new UnsupportedOperationException();
    }

    /** 更新数据库方言，后续读取使用当前字段 dbType。 */
    @Override
    public void setDbType(DbType dbType) {
        this.dbType = dbType;
    }

    /** 读取数据库方言，结果来自当前对象的 dbType 字段。 */
    @Override
    public DbType getDbType() {
        return dbType;
    }

    /** 将当前 SQLStructDataType 交给 SQLASTVisitor。访问器要求继续时，依次访问字段清单，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, fields);
        }
        visitor.endVisit(this);
    }

    /** 构造 SQLStructDataType 的副本，SQL 数据类型使用各自的 clone 复制。 */
    public SQLStructDataType clone() {
        SQLStructDataType x = new SQLStructDataType(dbType);

        for (Field field : fields) {
            x.addField(field.name, field.dataType.clone());
        }

        return x;
    }

    /** 返回对象持有的 fields 集合，调用方取得的是同一个容器引用。 */
    public List<Field> getFields() {
        return fields;
    }

    /** 追加字段，并把传入子节点的父引用指向当前 SQLStructDataType，使其能回溯所属语法结构。 */
    public Field addField(SQLName name, SQLDataType dataType) {
        Field field = new Field(name, dataType);
        field.setParent(this);
        fields.add(field);
        return field;
    }

    public int jdbcType() {
        return Types.STRUCT;
    }

    @Override
    public boolean isInt() {
        return false;
    }

    @Override
    public boolean isNumberic() {
        return false;
    }

    @Override
    public boolean isString() {
        return false;
    }

    @Override
    public boolean hasKeyLength() {
        return false;
    }

    /** 通用 SQL 的 FIELD 语法节点，保存名称节点、SQL 数据类型、选项集合等。 */
    public static class Field extends SQLObjectImpl {
        private SQLName name;
        private SQLDataType dataType;
        private final List<SQLAssignItem> options = new ArrayList<SQLAssignItem>();
        private String comment;
        private List<SQLColumnConstraint> constraints = new ArrayList<>();

        public Field(SQLName name, SQLDataType dataType) {
            setName(name);
            setDataType(dataType);
        }

        /** 将当前 Field 交给 SQLASTVisitor。访问器要求继续时，依次访问名称节点、SQL 数据类型、constraints，最后回调 endVisit。 */
        @Override
        protected void accept0(SQLASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, name);
                acceptChild(visitor, dataType);
                acceptChild(visitor, constraints);
            }
            visitor.endVisit(this);
        }

        /** 取得名称节点对应的 SQLName 子结构。 */
        public SQLName getName() {
            return name;
        }

        /** 设置名称节点，并把传入子节点的父引用指向当前 Field，使其能回溯所属语法结构。 */
        public void setName(SQLName x) {
            if (x != null) {
                x.setParent(this);
            }
            this.name = x;
        }

        /** 返回对象持有的 options 集合，调用方取得的是同一个容器引用。 */
        public List<SQLAssignItem> getOptions() {
            return options;
        }

        /** 取得 SQL 数据类型对应的 SQLDataType 子结构。 */
        public SQLDataType getDataType() {
            return dataType;
        }

        /** 设置 SQL 数据类型，并把传入子节点的父引用指向当前 Field，使其能回溯所属语法结构。 */
        public void setDataType(SQLDataType x) {
            if (x != null) {
                x.setParent(this);
            }
            this.dataType = x;
        }

        /** 读取注释，结果来自当前对象的 comment 字段。 */
        public String getComment() {
            return comment;
        }

        /** 更新注释，后续读取使用当前字段 comment。 */
        public void setComment(String comment) {
            this.comment = comment;
        }

        /** 追加约束，并把传入子节点的父引用指向当前 Field，使其能回溯所属语法结构。 */
        public void addConstraint(SQLColumnConstraint constraint) {
            if (constraint != null) {
                constraint.setParent(this);
            }
            this.constraints.add(constraint);
        }

        /** 返回对象持有的 constraints 集合，调用方取得的是同一个容器引用。 */
        public List<SQLColumnConstraint> getConstraints() {
            return constraints;
        }
    }
}
