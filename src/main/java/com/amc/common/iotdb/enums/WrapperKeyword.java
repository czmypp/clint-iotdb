package com.amc.common.iotdb.enums;

import com.amc.common.iotdb.segment.ISqlSegment;

public enum WrapperKeyword implements ISqlSegment {
    APPLY((String)null);

    private final String keyword;

    public String getSqlSegment() {
        return this.keyword;
    }

    private WrapperKeyword(final String keyword) {
        this.keyword = keyword;
    }
}
