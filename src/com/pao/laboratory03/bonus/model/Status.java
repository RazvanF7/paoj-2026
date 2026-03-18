package com.pao.laboratory03.bonus.model;

public enum Status {
    TODO {
        @Override
        public boolean treceLa(Status next) {
            return next == IN_PROGRESS || next == CANCELLED;
        }
    },
    IN_PROGRESS {
        @Override
        public boolean treceLa(Status next) {
            return next == DONE || next == CANCELLED;
        }
    },
    DONE {
        @Override
        public boolean treceLa(Status next) {
            return false;
        }
    },
    CANCELLED {
        @Override
        public boolean treceLa(Status next) {
            return false;
        }
    };

    public abstract boolean treceLa(Status next);
}
