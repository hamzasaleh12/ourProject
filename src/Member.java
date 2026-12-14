import java.time.LocalDate;

public class Member extends Person implements Payable {
    private Plan plan;
    private Sport sport;
    private boolean active;
    private final LocalDate joinDate;

    public Member(String id, String name, String phone, int age, Plan plan, Sport sport) {
        super(id, name, phone, age);
        this.plan = plan;
        this.sport = sport;
        this.active = true;
        this.joinDate = LocalDate.now();
    }

    public Plan getPlan() { return plan; }
    public void setPlan(Plan plan) { this.plan = plan; }
    public Sport getSport() { return sport; }
    public void setSport(Sport sport) { this.sport = sport; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public LocalDate getJoinDate() { return joinDate; }

    @Override
    public String getRole() { return "Member"; }

    @Override
    public double calculateAmount() {
        return active ? plan.getFee() : 0.0;
    }

    @Override
    public String getFinancialSummary() {
        return plan + " Plan (" + (int) plan.getFee() + " EGP/mo)";
    }
}
