package dev.civic.signalcheck;

/** Bounded foreground retry plan. Manual disconnect and lifecycle suspension cancel eligibility. */
final class ReconnectPolicy {
    private static final long[] DELAYS={0,3000,7000,15000};
    private boolean active,enabled;
    private int attempts;
    void resume(boolean allowed){active=true;enabled=allowed;attempts=0;}
    void suspend(){active=false;}
    void disable(){enabled=false;attempts=0;}
    void enable(){enabled=true;}
    void connected(boolean allowed){enabled=allowed;attempts=0;}
    long nextDelay(){return !active||!enabled||attempts>=DELAYS.length?-1:DELAYS[attempts++];}
}
