package com.alibaba.druid.sql.dialect.mysql.ast.statement;

import com.alibaba.druid.sql.ast.SQLExpr;
import com.alibaba.druid.sql.ast.SQLName;
import com.alibaba.druid.sql.dialect.mysql.ast.MySqlObjectImpl;
import com.alibaba.druid.sql.dialect.mysql.visitor.MySqlASTVisitor;

import java.util.ArrayList;
import java.util.List;

/** mysql 方言的 EXT PARTITION 语法节点，保存子项列表。 */
public class MySqlExtPartition extends MySqlObjectImpl implements Cloneable {
    private final List<Item> items = new ArrayList<Item>();

    /** 返回对象持有的 items 集合，调用方取得的是同一个容器引用。 */
    public List<Item> getItems() {
        return items;
    }

    /** 将当前 MySqlExtPartition 交给 MySqlASTVisitor，最后回调 endVisit。 */
    @Override
    public void accept0(MySqlASTVisitor visitor) {
        if (visitor.visit(this)) {
            for (int i = 0; i < items.size(); i++) {
                items.get(i).accept(visitor);
            }
        }
        visitor.endVisit(this);
    }

    /** 构造 MySqlExtPartition 的副本，将当前实现选择保留的内容带入返回节点。 */
    public MySqlExtPartition clone() {
        MySqlExtPartition x = new MySqlExtPartition();
        for (Item item : items) {
            Item item1 = item.clone();
            item1.setParent(x);
            x.items.add(item1);
        }
        return x;
    }

    /** mysql 方言的 ITEM 语法节点，保存 dbPartition、dbPartitionBy、tbPartition 等。 */
    public static class Item extends MySqlObjectImpl implements Cloneable {
        private SQLName dbPartition;
        private SQLExpr dbPartitionBy;
        private SQLName tbPartition;
        private SQLExpr tbPartitionBy;

        /** 将当前 Item 交给 MySqlASTVisitor。访问器要求继续时，依次访问 dbPartition、dbPartitionBy、tbPartition、tbPartitionBy，最后回调 endVisit。 */
        @Override
        public void accept0(MySqlASTVisitor visitor) {
            if (visitor.visit(this)) {
                acceptChild(visitor, dbPartition);
                acceptChild(visitor, dbPartitionBy);
                acceptChild(visitor, tbPartition);
                acceptChild(visitor, tbPartitionBy);
            }
            visitor.endVisit(this);
        }

        /** 构造 Item 的副本，dbPartition、dbPartitionBy、tbPartition 等使用各自的 clone 复制。 */
        public Item clone() {
            Item x = new Item();

            if (dbPartition != null) {
                x.setDbPartition(dbPartition.clone());
            }

            if (dbPartitionBy != null) {
                x.setDbPartitionBy(dbPartitionBy.clone());
            }

            if (tbPartition != null) {
                x.setTbPartition(tbPartition.clone());
            }

            if (tbPartitionBy != null) {
                x.setTbPartitionBy(tbPartitionBy.clone());
            }

            return x;
        }

        /** 取得 dbPartition 对应的 SQLName 子结构。 */
        public SQLName getDbPartition() {
            return dbPartition;
        }

        /** 设置 dbPartition，并把传入子节点的父引用指向当前 Item，使其能回溯所属语法结构。 */
        public void setDbPartition(SQLName x) {
            if (x != null) {
                x.setParent(this);
            }
            this.dbPartition = x;
        }

        /** 取得 tbPartition 对应的 SQLName 子结构。 */
        public SQLName getTbPartition() {
            return tbPartition;
        }

        /** 设置 tbPartition，并把传入子节点的父引用指向当前 Item，使其能回溯所属语法结构。 */
        public void setTbPartition(SQLName x) {
            if (x != null) {
                x.setParent(this);
            }
            this.tbPartition = x;
        }

        /** 取得 dbPartitionBy 对应的 SQLExpr 子结构。 */
        public SQLExpr getDbPartitionBy() {
            return dbPartitionBy;
        }

        /** 设置 dbPartitionBy，并把传入子节点的父引用指向当前 Item，使其能回溯所属语法结构。 */
        public void setDbPartitionBy(SQLExpr x) {
            if (x != null) {
                x.setParent(this);
            }
            this.dbPartitionBy = x;
        }

        /** 取得 tbPartitionBy 对应的 SQLExpr 子结构。 */
        public SQLExpr getTbPartitionBy() {
            return tbPartitionBy;
        }

        /** 设置 tbPartitionBy，并把传入子节点的父引用指向当前 Item，使其能回溯所属语法结构。 */
        public void setTbPartitionBy(SQLExpr x) {
            if (x != null) {
                x.setParent(this);
            }
            this.tbPartitionBy = x;
        }
    }
}
