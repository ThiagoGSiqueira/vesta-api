package com.vesta.vesta_api.domain.event.model;

public enum EventStatus {
    QUOTE {
        @Override
        public boolean canTransitionTo(EventStatus next) {
            return next == CONFIRMED || next == CANCELED   ;
        }
    },
    CONFIRMED {
        @Override
        public boolean canTransitionTo(EventStatus next) {
            return next == COMPLETED || next == CANCELED;
        }
    },
    COMPLETED {
        @Override
        public boolean canTransitionTo(EventStatus next) {
            return false;
        }
    },
    CANCELED {
        @Override
        public boolean canTransitionTo(EventStatus next) {
            return false;
        }
    };

    public abstract boolean canTransitionTo(EventStatus next);
}
