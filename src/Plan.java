public enum Plan {
    BASIC("Basic", 250),
    SILVER("Silver", 450),
    GOLD("Gold", 700),
    PLATINUM("Platinum", 1100);

    private final String label;
    private final double fee;

    Plan(String label, double fee) {
        this.label = label;
        this.fee = fee;
    }

    public double getFee() { return fee; }

    @Override
    public String toString() { return label; }
}
