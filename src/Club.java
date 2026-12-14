import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Club {
    private static final String DATA_FILE = "abh_club_data.ser";
    private final ArrayList<Member> members = new ArrayList<>();
    private final ArrayList<Coach> coaches = new ArrayList<>();

    public Club() {
        if (!loadData()) {
            seedDemoData();
            saveData();
        }
    }

    // ===== 1. إضافة وتعديل وحذف المشتركين =====
    public void addMember(String id, String name, String phone, String ageText, Plan plan, Sport sport) throws IllegalArgumentException {
        int age = parsePositiveInt(ageText, "Please enter a valid numeric age.");
        Member m = new Member(id.trim(), name.trim(), phone.trim(), age, plan, sport);
        addMember(m);
    }

    public void addMember(Member m) throws IllegalArgumentException {
        validatePerson(m.getId(), m.getName(), m.getPhone(), m.getAge());
        if (findMemberById(m.getId()) != null) throw new IllegalArgumentException("Member ID already exists!");
        members.add(m);
        saveData();
    }

    public void updateMember(String id, String name, String phone, String ageText, Plan plan, Sport sport) throws IllegalArgumentException {
        int age = parsePositiveInt(ageText, "Please enter a valid numeric age.");
        updateMember(id, name, phone, age, plan, sport);
    }

    public void updateMember(String id, String name, String phone, int age, Plan plan, Sport sport) throws IllegalArgumentException {
        Member m = findMemberById(id);
        if (m == null) throw new IllegalArgumentException("Select a member from the table first!");
        validatePerson(id, name, phone, age);
        m.setName(name.trim());
        m.setPhone(phone.trim());
        m.setAge(age);
        m.setPlan(plan);
        m.setSport(sport);
        saveData();
    }

    public void toggleMemberStatus(String id) {
        Member m = findMemberById(id);
        if (m != null) {
            m.setActive(!m.isActive());
            saveData();
        }
    }

    public void removeMember(String id) {
        members.removeIf(m -> m.getId().equalsIgnoreCase(id));
        saveData();
    }

    public Member findMemberById(String id) {
        for (Member m : members)
            if (m.getId().equalsIgnoreCase(id.trim())) return m;
        return null;
    }

    // ===== 2. البحث والفلترة والترتيب =====
    public ArrayList<Member> getFilteredAndSortedMembers(String query, String sportFilter, int sortMode) {
        String q = (query == null) ? "" : query.trim().toLowerCase();
        ArrayList<Member> result = new ArrayList<>();

        for (Member m : members) {
            boolean matchesQuery = m.getName().toLowerCase().contains(q)
                    || m.getId().toLowerCase().contains(q)
                    || m.getPhone().contains(q);

            boolean matchesSport = sportFilter == null || "All Sports".equals(sportFilter)
                    || m.getSport().toString().equals(sportFilter);

            if (matchesQuery && matchesSport) {
                result.add(m);
            }
        }

        if (sortMode == 1) {
            result.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        } else if (sortMode == 2) {
            result.sort((a, b) -> Double.compare(b.calculateAmount(), a.calculateAmount()));
        } else if (sortMode == 3) {
            result.sort(Comparator.comparingInt(Person::getAge));
        }

        return result;
    }

    // ===== 3. إدارة المدربين =====
    public void addCoach(String id, String name, String phone, String ageText, Sport specialty, String salaryText, String expText) throws IllegalArgumentException {
        int age = parsePositiveInt(ageText, "Age must be a valid number.");
        double salary = parsePositiveDouble(salaryText);
        int exp = parsePositiveInt(expText, "Experience years must be a valid number.");
        Coach c = new Coach(id.trim(), name.trim(), phone.trim(), age, specialty, (int) salary, exp);
        addCoach(c);
    }

    public void addCoach(Coach c) throws IllegalArgumentException {
        validatePerson(c.getId(), c.getName(), c.getPhone(), c.getAge());
        if (c.getBaseSalary() <= 0) throw new IllegalArgumentException("Salary must be greater than 0");
        if (c.getExperienceYears() < 0) throw new IllegalArgumentException("Experience cannot be negative");
        for (Coach existing : coaches)
            if (existing.getId().equalsIgnoreCase(c.getId().trim()))
                throw new IllegalArgumentException("Coach ID already exists!");
        coaches.add(c);
        saveData();
    }

    public void removeCoach(String id) {
        coaches.removeIf(c -> c.getId().equalsIgnoreCase(id));
        saveData();
    }

    private void validatePerson(String id, String name, String phone, int age) throws IllegalArgumentException {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("ID is required");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Full Name is required");
        if (phone == null || phone.trim().length() < 8) throw new IllegalArgumentException("Enter a valid phone number");
        if (age < 5 || age > 100) throw new IllegalArgumentException("Age must be between 5 and 100");
    }

    private int parsePositiveInt(String text, String errorMsg) throws IllegalArgumentException {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(errorMsg);
        }
    }

    private double parsePositiveDouble(String text) throws IllegalArgumentException {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Salary must be a valid number.");
        }
    }

    // ===== 5. الإحصائيات وتعدد الأشكال =====
    public ArrayList<Member> getMembers() { return members; }
    public ArrayList<Coach> getCoaches() { return coaches; }

    public ArrayList<Person> getAllPeople() {
        ArrayList<Person> all = new ArrayList<>();
        all.addAll(members);
        all.addAll(coaches);
        return all;
    }

    public int getActiveMembersCount() {
        int count = 0;
        for (Member m : members) if (m.isActive()) count++;
        return count;
    }

    public double getTotalRevenue() {
        double sum = 0;
        for (Member m : members) sum += m.calculateAmount();
        return sum;
    }

    public double getTotalPayroll() {
        double sum = 0;
        for (Coach c : coaches) sum += c.calculateAmount();
        return sum;
    }

    public double getNetProfit() {
        return getTotalRevenue() - getTotalPayroll();
    }

    public int getMemberCountBySport(Sport sport) {
        int count = 0;
        for (Member m : members) if (m.getSport() == sport) count++;
        return count;
    }

    public double getRevenueBySport(Sport sport) {
        double sum = 0;
        for (Member m : members) if (m.getSport() == sport) sum += m.calculateAmount();
        return sum;
    }

    // ===== 6. الحفظ والاسترجاع وتصدير CSV =====
    public void saveData() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(members);
            out.writeObject(coaches);
        } catch (IOException ignored) {}
    }

    @SuppressWarnings("unchecked")
    private boolean loadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return false;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            members.clear();
            coaches.clear();
            members.addAll((ArrayList<Member>) in.readObject());
            coaches.addAll((ArrayList<Coach>) in.readObject());
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void resetDemoData() {
        members.clear();
        coaches.clear();
        seedDemoData();
        saveData();
    }

    private void seedDemoData() {
        members.add(new Member("M-101", "Omar Khaled", "01012345678", 22, Plan.PLATINUM, Sport.FOOTBALL));
        members.add(new Member("M-102", "Hamza Saleh", "01123456789", 20, Plan.GOLD, Sport.SWIMMING));
        members.add(new Member("M-103", "Youssef Adel", "01234567890", 25, Plan.SILVER, Sport.TENNIS));
        members.add(new Member("M-104", "Mariam Tarek", "01545678901", 19, Plan.GOLD, Sport.BASKETBALL));
        members.add(new Member("M-105", "Karim Nabil", "01098765432", 27, Plan.PLATINUM, Sport.TENNIS));
        Member expired = new Member("M-106", "Hana Sameh", "01187654321", 21, Plan.BASIC, Sport.VOLLEYBALL);
        expired.setActive(false);
        members.add(expired);

        coaches.add(new Coach("C-201", "Capt. Ahmed Hassan", "01000112233", 36, Sport.FOOTBALL, 1200, 6));
        coaches.add(new Coach("C-202", "Capt. Nour El-Din", "01111223344", 31, Sport.SWIMMING, 1100, 4));
        coaches.add(new Coach("C-203", "Capt. Tamer Fouad", "01222334455", 40, Sport.BASKETBALL, 1300, 8));
    }

    public void exportMembersToCSV(File file) throws IOException {
        try (PrintWriter pw = new PrintWriter(file, StandardCharsets.UTF_8)) {
            pw.println("ID,Name,Phone,Age,Sport,Plan,Status,Monthly Fee (EGP),Join Date");
            for (Member m : members) {
                pw.printf("%s,%s,%s,%d,%s,%s,%s,%.0f,%s%n",
                        m.getId(), m.getName(), m.getPhone(), m.getAge(),
                        m.getSport(), m.getPlan(), m.isActive() ? "ACTIVE" : "EXPIRED",
                        m.calculateAmount(), m.getJoinDate());
            }
        }
    }
}