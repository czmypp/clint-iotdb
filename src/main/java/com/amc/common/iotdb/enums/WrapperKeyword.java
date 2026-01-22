package com.amc.common.iotdb.enums;

import com.amc.common.iotdb.segment.ISqlSegment;

@SuppressWarnings("unused")
public enum WrapperKeyword implements ISqlSegment {
    APPLY(null);

    private final String keyword;

    public String getSqlSegment() {
        return this.keyword;
    }

    WrapperKeyword(final String keyword) {
        this.keyword = keyword;
    }
}
