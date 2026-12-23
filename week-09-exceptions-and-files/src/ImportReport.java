/*
 * Week 9, session 2 - Files
 *
 * What happened when a transactions file was read: how many lines were
 * applied, which ones the bank refused, and which ones could not be read
 * at all. A refused line is a real transaction the bank said no to. A
 * broken line is bad data. Keeping them apart tells the reader whom to
 * ask: the customer, or whoever wrote the file.
 */
import java.util.ArrayList;
import java.util.List;

public class ImportReport {

    private int applied;
    private final List<String> refused = new ArrayList<>();
    private final List<String> broken = new ArrayList<>();

    public void recordApplied() {
        applied++;
    }

    public void recordRefused(int lineNumber, String reason) {
        refused.add("line " + lineNumber + ": " + reason);
    }

    public void recordBroken(int lineNumber, String reason) {
        broken.add("line " + lineNumber + ": " + reason);
    }

    public int getAppliedCount() {
        return applied;
    }

    public List<String> getRefused() {
        return List.copyOf(refused);
    }

    public List<String> getBroken() {
        return List.copyOf(broken);
    }

    @Override
    public String toString() {
        return String.format("%d applied, %d refused, %d broken",
                applied, refused.size(), broken.size());
    }
}
