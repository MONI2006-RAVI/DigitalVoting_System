import java.util.*;

/**
 * Digital Voter System
 * - Valid Voter ID range: 100 to 100000 (inclusive)
 * - Parties: TVK, DMK, ADMK, BJP, INC, CPI, NOTA
 * - Detects fake IDs (outside range / non-numeric), prevents double voting
 * - Shows totals and per-party counts
 */
public class DigitalVoterSystem {

    private static final int MIN_ID = 100;
    private static final int MAX_ID = 100000;

    // Keep party order stable for neat result printing
    private static final List<String> PARTIES = Arrays.asList(
            "TVK", "DMK", "ADMK", "BJP", "INC", "CPI", "NOTA"
    );

    // Vote tally
    private final Map<String, Integer> votes = new LinkedHashMap<>();

    // Track who already voted (unique valid voter IDs)
    private final Set<Integer> votedIds = new HashSet<>();

    // Stats
    private int fakeIdAttempts = 0;
    private int duplicateVoteAttempts = 0;
    private int invalidPartyAttempts = 0;
    private int totalInteractions = 0; // every time someone tries to vote (valid or not)

    public DigitalVoterSystem() {
        for (String p : PARTIES) {
            votes.put(p, 0);
        }
    }

    private boolean isValidId(int id) {
        return id >= MIN_ID && id <= MAX_ID;
    }

    private void castVote(Scanner sc) {
        totalInteractions++;

        System.out.print("Enter Voter ID (" + MIN_ID + "-" + MAX_ID + "): ");
        String idStr = sc.nextLine().trim();
        int id;

        try {
            id = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            System.out.println("❌ Fake Voter ID (non-numeric). Vote rejected.");
            fakeIdAttempts++;
            return;
        }

        if (!isValidId(id)) {
            System.out.println("❌ Fake Voter ID (out of range). Vote rejected.");
            fakeIdAttempts++;
            return;
        }

        if (votedIds.contains(id)) {
            System.out.println("⚠ Duplicate vote attempt detected. Vote rejected.");
            duplicateVoteAttempts++;
            return;
        }

        // Party selection
        System.out.println("Select Party to vote:");
        for (int i = 0; i < PARTIES.size(); i++) {
            System.out.printf("  %d) %s%n", i + 1, PARTIES.get(i));
        }
        System.out.print("Enter choice (1-" + PARTIES.size() + ") or party name: ");
        String choice = sc.nextLine().trim().toUpperCase();

        String chosenParty = null;

        // Try numeric choice first
        if (choice.matches("\\d+")) {
            int idx = Integer.parseInt(choice) - 1;
            if (idx >= 0 && idx < PARTIES.size()) {
                chosenParty = PARTIES.get(idx);
            }
        } else {
            // Try matching by party code/name
            for (String p : PARTIES) {
                if (p.equalsIgnoreCase(choice)) {
                    chosenParty = p;
                    break;
                }
            }
        }

        if (chosenParty == null) {
            System.out.println("❌ Invalid party selection. Vote rejected.");
            invalidPartyAttempts++;
            return;
        }

        // All good — record the vote
        votedIds.add(id);
        votes.put(chosenParty, votes.get(chosenParty) + 1);
        System.out.println("✅ Vote recorded for " + chosenParty + ". Thank you!");
    }

    private void showResults() {
        System.out.println("\n===== LIVE RESULTS =====");
        int totalValidVotes = votedIds.size();

        // Per-party counts
        for (String p : PARTIES) {
            System.out.printf("%-5s : %d%n", p, votes.get(p));
        }

        // Find leader(s)
        int maxVotes = votes.values().stream().mapToInt(i -> i).max().orElse(0);
        List<String> leaders = new ArrayList<>();
        for (String p : PARTIES) {
            if (votes.get(p) == maxVotes && maxVotes > 0) leaders.add(p);
        }

        System.out.println("------------------------");
        System.out.println("Total unique voter IDs (valid voters): " + votedIds.size());
        System.out.println("Total valid votes                  : " + totalValidVotes);
        System.out.println("Fake ID attempts                   : " + fakeIdAttempts);
        System.out.println("Duplicate vote attempts            : " + duplicateVoteAttempts);
        System.out.println("Invalid party attempts             : " + invalidPartyAttempts);
        System.out.println("Total interactions (all attempts)  : " + totalInteractions);

        if (maxVotes == 0) {
            System.out.println("Current Leader                     : (no votes yet)");
        } else if (leaders.size() == 1) {
            System.out.println("Current Leader                     : " + leaders.get(0) + " (" + maxVotes + ")");
        } else {
            System.out.println("Current Leaders (tie)              : " + String.join(", ", leaders) + " (" + maxVotes + " each)");
        }
        System.out.println("========================\n");
    }

    private void resetAll(Scanner sc) {
        System.out.print("Are you sure you want to reset everything? (yes/no): ");
        String ans = sc.nextLine().trim().toLowerCase();
        if (!ans.equals("yes")) {
            System.out.println("Reset canceled.");
            return;
        }
        votes.replaceAll((k, v) -> 0);
        votedIds.clear();
        fakeIdAttempts = 0;
        duplicateVoteAttempts = 0;
        invalidPartyAttempts = 0;
        totalInteractions = 0;
        System.out.println("🔄 All data reset.");
    }

    public void run() {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("==== DIGITAL VOTER SYSTEM ====");
            System.out.println("1) Cast Vote");
            System.out.println("2) Show Results / Totals");
            System.out.println("3) Show Allowed Parties");
            System.out.println("4) Reset All Data");
            System.out.println("5) Exit");
            System.out.print("Choose an option: ");

            String input = sc.nextLine().trim();
            System.out.println();

            switch (input) {
                case "1":
                    castVote(sc);
                    break;
                case "2":
                    showResults();
                    break;
                case "3":
                    System.out.println("Allowed Parties: " + String.join(", ", PARTIES) + "\n");
                    break;
                case "4":
                    resetAll(sc);
                    break;
                case "5":
                    System.out.println("Goodbye!");
                    sc.close();
                    return;
                default:
                    System.out.println("Invalid option. Try again.\n");
            }
        }
    }

    public static void main(String[] args) {
        new DigitalVoterSystem().run();
    }
}