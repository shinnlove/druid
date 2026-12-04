package com.alibaba.druid.sql.ast;

import com.alibaba.druid.sql.visitor.SQLASTVisitor;

/** 通用 SQL 的 ANN INDEX 语法节点，保存索引类型、rtIndexType、distance。 */
public class SQLAnnIndex extends SQLObjectImpl {
    private int indexType;
    private int rtIndexType;
    private Distance distance;

    /** 构造 SQLAnnIndex 的副本，将当前实现选择保留的内容带入返回节点。 */
    public SQLAnnIndex clone() {
        SQLAnnIndex x = new SQLAnnIndex();
        x.indexType = indexType;
        x.rtIndexType = rtIndexType;
        x.distance = distance;
        return x;
    }

    /** 将当前 SQLAnnIndex 交给 SQLASTVisitor，最后回调 endVisit。 */
    @Override
    protected void accept0(SQLASTVisitor v) {
        v.visit(this);
        v.endVisit(this);
    }

    /** 将传入配置转换为 IndexType.of(type) 后写入 indexType。 */
    public void setIndexType(String type) {
        this.indexType = IndexType.of(type);
    }

    public void setIndexType(IndexType indexType, boolean state) {
        if (state) {
            this.indexType |= indexType.mask;
        } else {
            this.indexType &= ~indexType.mask;
        }
    }

    public void setRtIndexType(IndexType indexType, boolean state) {
        if (state) {
            this.rtIndexType |= indexType.mask;
        } else {
            this.rtIndexType &= ~indexType.mask;
        }
    }

    /** 将传入配置转换为 IndexType.of(type) 后写入 rtIndexType。 */
    public void setRtIndexType(String type) {
        this.rtIndexType = IndexType.of(type);
    }

    /** 读取索引类型，结果来自当前对象的 indexType 字段。 */
    public int getIndexType() {
        return indexType;
    }

    /** 读取 SQLAnnIndex 保存的 rtIndexType 数值。 */
    public int getRtIndexType() {
        return rtIndexType;
    }

    /** 取得 distance 的 Distance 表示，供解析后的节点读取使用。 */
    public Distance getDistance() {
        return distance;
    }

    /** 用传入的 Distance 替换当前 Distance 属性引用。 */
    public void setDistance(Distance distance) {
        this.distance = distance;
    }

    public void setDistance(String distance) {
        if (distance == null) {
            this.distance = null;
            return;
        }

        if (distance.equalsIgnoreCase("Hamming")) {
            this.distance = Distance.Hamming;
        } else if (distance.equalsIgnoreCase("SquaredEuclidean")) {
            this.distance = Distance.SquaredEuclidean;
        } else if (distance.equalsIgnoreCase("DotProduct")) {
            this.distance = Distance.DotProduct;
        }
    }

    /** 列举通用 SQL 节点的 IndexType 取值，包括 Flat、FastIndex。 */
    public static enum IndexType {
        Flat(1), FastIndex(2);

        public final int mask;

        IndexType(int ordinal) {
            mask = (1 << ordinal);
        }

        private static int of(String type) {
            if (type == null || type.length() == 0) {
                return 0;
            }

            int v = 0;
            String[] items = type.split(",");
            for (String item : items) {
                if (item.trim().equalsIgnoreCase("Flat")) {
                    v |= Flat.mask;
                } else if (item.trim().equalsIgnoreCase("FastIndex")
                        || item.trim().equalsIgnoreCase("FAST_INDEX")) {
                    v |= FastIndex.mask;
                }
            }
            return v;
        }
    }

    /** 列举通用 SQL 节点的 Distance 取值，包括 Hamming、SquaredEuclidean、DotProduct。 */
    public enum Distance {
        Hamming,
        SquaredEuclidean,
        DotProduct // desc
    }
}
