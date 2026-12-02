package com.stalemated.libtest.config.model;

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
