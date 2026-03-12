package org.example.entity;

import java.util.concurrent.atomic.AtomicInteger;

public class Inventory {
    private String productId;
    private Integer totalCount;
    private Integer blockedCount;
    private Integer confirmedCount;

    public Inventory(String productId, Integer totalCount) {
        this.productId = productId;
        this.totalCount = totalCount;
        this.blockedCount = 0;
        this.confirmedCount = 0;
    }


    public void setTotalCount(Integer totalCount) {
        this.totalCount = totalCount;
    }

    public void setBlockedCount(Integer blockedCount) {
        this.blockedCount = blockedCount;
    }

    public void setConfirmedCount(Integer confirmedCount) {
        this.confirmedCount = confirmedCount;
    }

    public String getProductId() {
        return productId;
    }

    public Integer getTotalCount() {
        return totalCount;
    }

    public Integer getBlockedCount() {
        return blockedCount;
    }

    public Integer getConfirmedCount() {
        return confirmedCount;
    }
}
