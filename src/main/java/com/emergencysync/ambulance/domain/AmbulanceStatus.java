package com.emergencysync.ambulance.domain;

public enum AmbulanceStatus {

    AVAILABLE {
        @Override
        public AmbulanceStatus getNextStatus() { return DISPATCHED; }
    },
    DISPATCHED {
        @Override
        public AmbulanceStatus getNextStatus() { return ON_SCENE; }
    },
    ON_SCENE {
        @Override
        public AmbulanceStatus getNextStatus() { return TRANSPORTING; }
    },
    TRANSPORTING {
        @Override
        public AmbulanceStatus getNextStatus() { return AT_HOSPITAL; }
    },
    AT_HOSPITAL {
        @Override
        public AmbulanceStatus getNextStatus() { return RETURNING; }
    },
    RETURNING {
        @Override
        public AmbulanceStatus getNextStatus() { return AVAILABLE; }
    };

    public abstract AmbulanceStatus getNextStatus();

    public boolean isValidTransition(AmbulanceStatus nextStatus) {
        return this.getNextStatus() == nextStatus;
    }
}
