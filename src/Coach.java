public class Coach extends Person implements Payable {
    private Sport specialty;
    private int baseSalary;
    private int experienceYears;

    public Coach(String id, String name, String phone, int age, Sport specialty, int baseSalary, int experienceYears) {
        super(id, name, phone, age);
        this.specialty = specialty;
        this.baseSalary = baseSalary;
        this.experienceYears = experienceYears;
    }
    public Sport getSpecialty() { return specialty; }
    public int getBaseSalary() { return baseSalary; }
    public int getExperienceYears() { return experienceYears; }

    @Override
    public String getRole() { return "Coach"; }

    @Override
    public double calculateAmount() {
        return baseSalary + (experienceYears * 2500);
    }

    @Override
    public String getFinancialSummary() {
        return specialty + " Coach (" +  calculateAmount() + " EGP/mo)";
    }
}
