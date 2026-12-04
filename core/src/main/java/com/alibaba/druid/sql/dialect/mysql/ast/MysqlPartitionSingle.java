package com.alibaba.druid.sql.dialect.mysql.ast;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLPartitionSingle;
import com.alibaba.druid.sql.ast.SQLSubPartition;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

/** mysql 方言的 PARTITION SINGLE 语法节点，保存 dataDirectory、indexDirectory、maxRows 等。 */
public class MysqlPartitionSingle extends SQLPartitionSingle implements MySqlObject {
    protected SQLExpr dataDirectory;
    protected SQLExpr indexDirectory;
    protected SQLExpr maxRows;
    protected SQLExpr minRows;
    protected SQLExpr engine;
    protected SQLExpr comment;

    /** 取得 indexDirectory 对应的 SQLExpr 子结构。 */
    public SQLExpr getIndexDirectory() {
        return indexDirectory;
    }

    /** 设置 indexDirectory，并把传入子节点的父引用指向当前 MysqlPartitionSingle，使其能回溯所属语法结构。 */
    public void setIndexDirectory(SQLExpr indexDirectory) {
        if (indexDirectory != null) {
            indexDirectory.setParent(this);
        }
        this.indexDirectory = indexDirectory;
    }

    /** 取得 dataDirectory 对应的 SQLExpr 子结构。 */
    public SQLExpr getDataDirectory() {
        return dataDirectory;
    }

    /** 设置 dataDirectory，并把传入子节点的父引用指向当前 MysqlPartitionSingle，使其能回溯所属语法结构。 */
    public void setDataDirectory(SQLExpr dataDirectory) {
        if (dataDirectory != null) {
            dataDirectory.setParent(this);
        }
        this.dataDirectory = dataDirectory;
    }

    /** 取得 maxRows 对应的 SQLExpr 子结构。 */
    public SQLExpr getMaxRows() {
        return maxRows;
    }

    /** 设置 maxRows，并把传入子节点的父引用指向当前 MysqlPartitionSingle，使其能回溯所属语法结构。 */
    public void setMaxRows(SQLExpr maxRows) {
        if (maxRows != null) {
            maxRows.setParent(this);
        }
        this.maxRows = maxRows;
    }

    /** 取得 minRows 对应的 SQLExpr 子结构。 */
    public SQLExpr getMinRows() {
        return minRows;
    }

    /** 设置 minRows，并把传入子节点的父引用指向当前 MysqlPartitionSingle，使其能回溯所属语法结构。 */
    public void setMinRows(SQLExpr minRows) {
        if (minRows != null) {
            minRows.setParent(this);
        }
        this.minRows = minRows;
    }

    /** 取得存储引擎对应的 SQLExpr 子结构。 */
    public SQLExpr getEngine() {
        return engine;
    }

    /** 设置存储引擎，并把传入子节点的父引用指向当前 MysqlPartitionSingle，使其能回溯所属语法结构。 */
    public void setEngine(SQLExpr engine) {
        if (engine != null) {
            engine.setParent(this);
        }
        this.engine = engine;
    }

    /** 取得注释对应的 SQLExpr 子结构。 */
    public SQLExpr getComment() {
        return comment;
    }

    /** 设置注释，并把传入子节点的父引用指向当前 MysqlPartitionSingle，使其能回溯所属语法结构。 */
    public void setComment(SQLExpr comment) {
        if (comment != null) {
            comment.setParent(this);
        }
        this.comment = comment;
    }

    /** 构造 MysqlPartitionSingle 的副本，名称节点、subPartitionsCount 计数、p 等使用各自的 clone 复制。 */
    @Override
    public MysqlPartitionSingle clone() {
        MysqlPartitionSingle x = new MysqlPartitionSingle();

        if (name != null) {
            x.setName(name.clone());
        }

        if (subPartitionsCount != null) {
            x.setSubPartitionsCount(subPartitionsCount.clone());
        }

        for (SQLSubPartition p : subPartitions) {
            SQLSubPartition p2 = p.clone();
            p2.setParent(x);
            x.subPartitions.add(p2);
        }

        if (values != null) {
            x.setValues(values.clone());
        }

        if (dataDirectory != null) {
            x.setDataDirectory(dataDirectory.clone());
        }
        if (indexDirectory != null) {
            x.setDataDirectory(indexDirectory.clone());
        }
        if (maxRows != null) {
            x.setDataDirectory(maxRows.clone());
        }
        if (minRows != null) {
            x.setDataDirectory(minRows.clone());
        }
        if (engine != null) {
            x.setDataDirectory(engine.clone());
        }
        if (comment != null) {
            x.setDataDirectory(comment.clone());
        }

        return x;
    }

    /** 将当前 MysqlPartitionSingle 交给 MySqlASTVisitor。访问器要求继续时，依次访问名称节点、值列表、dataDirectory、indexDirectory 等，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            acceptChild(visitor, name);
            acceptChild(visitor, values);
            acceptChild(visitor, dataDirectory);
            acceptChild(visitor, indexDirectory);
            acceptChild(visitor, maxRows);
            acceptChild(visitor, minRows);
            acceptChild(visitor, engine);
            acceptChild(visitor, comment);
            acceptChild(visitor, subPartitionsCount);
            acceptChild(visitor, subPartitions);
            acceptChild(visitor, locality);
            acceptChild(visitor, tablespace);
        }
        visitor.endVisit(this);
    }
}
