/*
 * Week 10 - Maps and sets
 *
 * What happened when a transactions file was read. Since week 9: how many
 * lines were applied, which ones the bank refused, and which ones could
 * not be read at all.
 *
 * New in week 10:
 *
 *   skipped           lines whose transaction id the bank had already
 *                     applied. Importing the same file twice now skips
 *                     every line the first import applied.
 *   refusalsByReason  how many refusals of each kind. The counting
 *                     pattern: one key per kind, and getOrDefault starts
 *                     each count at 0. A TreeMap prints the kinds sorted.
 */
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class ImportReport {

    private int applied;
    private int skipped;
    private final List<String> refused = new ArrayList<>();
    private final List<String> broken = new ArrayList<>();
    private final Map<String, Integer> refusalsByReason = new TreeMap<>();

    public void recordApplied() {
        applied++;
    }

    public void recordSkipped() {
        skipped++;
    }

    /*
     * The kind of refusal is the name of the exception's class, such as
     * InsufficientFundsException. getClass() answers the class of the
     * object itself, the subclass, not the declared type BankException.
     */
    public void recordRefused(int lineNumber, BankException reason) {
        refused.add("line " + lineNumber + ": " + reason.getMessage());
        String kind = reason.getClass().getSimpleName();
        refusalsByReason.put(kind, refusalsByReason.getOrDefault(kind, 0) + 1);
    }

    public void recordBroken(int lineNumber, String reason) {
        broken.add("line " + lineNumber + ": " + reason);
    }

    public int getAppliedCount() {
        return applied;
    }

    public int getSkippedCount() {
        return skipped;
    }

    public List<String> getRefused() {
        return List.copyOf(refused);
    }

    public List<String> getBroken() {
        return List.copyOf(broken);
    }

    // A copy, so the caller cannot change the counts, and still sorted.
    public Map<String, Integer> getRefusalsByReason() {
        return new TreeMap<>(refusalsByReason);
    }

    @Override
    public String toString() {
        return String.format("%d applied, %d skipped, %d refused, %d broken",
                applied, skipped, refused.size(), broken.size());
    }
}
