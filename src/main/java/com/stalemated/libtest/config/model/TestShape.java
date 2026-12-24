package com.stalemated.libtest.config.model;

import com.stalemated.lib.config.annotation.SharedEnumNames;

@SharedEnumNames("s_lib_test_mod.shape")
public enum TestShape {
    ROUND {
        @Override
        public int corners() {
            return 0;
        }
    },
    SQUARE {
        @Override
        public int corners() {
            return 4;
        }
    };

    public abstract int corners();
}
