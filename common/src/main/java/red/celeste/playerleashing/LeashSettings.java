package red.celeste.playerleashing;

public interface LeashSettings {
    boolean isEnabled();
    int getDistanceMin();
    int getDistanceMax();
    boolean allowLeashedRemoveFenceKnot();
}
